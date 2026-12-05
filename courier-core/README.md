# Courier

Replicates changes from a source database to other stations with a transactional outbox on the source and
an inbox on each destination, and can backfill existing data to a station added later. This is how to use it,
from start to end.

## 1. What you need

Courier works through a few interfaces: `StationRepository`, `OutboxRepository`, `InboxRepository`,
`BackfillJobRepository`, `BackfillJobStepRepository`, `TransactionExecutor` and `ReplicationGate`. The examples below
assume you have an instance of each, named after its type: `stationRepository`, `outboxRepository` and so on.

The model classes (`Station`, `Outbox`, `Inbox`, `BackfillJob`, `BackfillJobStep`) are plain objects: create them with
`new`. Payloads can be encrypted at rest with a `PayloadCryptography`; `PayloadCryptography.none()` stores them as they
are.

## 2. Register stations

A destination or a source is a `Station`. Events are addressed to station IDs.

```java
Station station = new Station();
station.setName("branch-1");
stationRepository.save(station);      // station.getId() is now set
```

## 3. Define events

```java
public record ProductUpserted(String sku, String name, long price) implements Event {}
```

Events must be self-contained: carry the full state the destination needs, so applying one never depends on
reading other data.

Replaying events in order reproduces the source's final state only under some conditions on how you write them, such
as building an event from rows you read after locking them. [docs/outbox/ordering.md](docs/outbox/ordering.md) has the
reasoning.

Provide an `EventSerializer` and `EventDeserializer` that turn an event into the payload string and back (for example
JSON).

## 4. Register events and handlers

Group a feature's events and handlers in an `EventModule`. The type name is stored with each message, so the
source and the destination must use the same name.

```java
public class ProductEventModule implements EventModule {
  private final EventHandler<ProductUpserted> productUpsertedHandler;

  public ProductEventModule(EventHandler<ProductUpserted> productUpsertedHandler) {
    this.productUpsertedHandler = productUpsertedHandler;
  }

  @Override
  public EventRegistry eventRegistry() {
    return EventRegistry.builder().registerEvent("ProductUpserted", ProductUpserted.class).build();
  }

  @Override
  public EventHandlerRegistry eventHandlerRegistry() {
    return EventHandlerRegistry.builder().registerEventHandler(ProductUpserted.class, productUpsertedHandler).build();
  }
}
```

A module that only sends events can return `EventHandlerRegistry.builder().build()`. Combine all modules into one
context and use its registries everywhere below:

```java
EventContext context = EventContext.builder()
  .addModule(productEventModule)
  .addModule(otherFeatureModule)
  .build();
```

## 5. Write business changes and events together

`OutboxTransactionExecutor` runs your operation and stores the events in the same new transaction. Your operation
returns the result and the event to send to each destination station:

```java
OutboxTransactionExecutor outboxExecutor = new DefaultOutboxTransactionExecutor(
  outboxRepository,
  transactionExecutor,
  replicationGate,
  context.eventRegistry(),
  eventSerializer
);

Product saved = outboxExecutor.execute(() -> {
  Product product = productRepository.upsert(input);
  ProductUpserted event = ProductUpserted.of(product);
  Map<Long, ProductUpserted> eventsByDestination = Map.of(1L, event, 2L, event);
  return new TransactionalOperationResult<>(product, eventsByDestination);
}).result();
```

Each map entry is one message: destination station ID → event. A station that isn't in the map gets nothing. Call
it outside a transaction: it opens its own and throws if one is already open, so put every write that must commit with
the events inside the operation. When `execute` returns, the writes and the events are committed.

`OutboxTransactionExecutor` is an interface, so an application can wrap `DefaultOutboxTransactionExecutor`, for
example to start publishing to the destinations as soon as `execute` returns.

The executor runs your operation in a transaction with the gate held shared. Work out the destinations inside the
operation, not before it, so a station added by a backfill job is seen by every write that starts after the job is
created.

Writes keep running while a station is backfilled, and every event is sent. A row can therefore reach the station
twice, once live and once copied, and a live event can arrive before the copy of its row. That is safe when events
follow these rules:

- **Each event carries a row's full current state**, not a change. `ProductUpserted(sku, category, name, price, tags)`,
  not `ProductRenamed(sku, name)` or `ProductTagAdded(sku, tag)`. Applying it creates the row or overwrites it.
- **Embed the rows an event refers to**, such as the product's category and tags, so the station can apply it before
  it has them. Their own events still keep them up to date.
- **Lock what you read into an event with `FOR SHARE`**, in the write and in the backfill source. A concurrent write to
  those rows then commits before the read, or waits until the event is in the outbox, so for each row the events land
  in the outbox in the order the changes happened.
- **Handlers upsert by key, and a delete of a row that isn't there does nothing.** A row that was deleted before the
  backfill reached it is never copied, but its delete still arrives.

## 6. Publish the outbox

Implement `OutboxTransporter` to deliver a batch of outbox rows to a station (for example over HTTP). Throw
`OutboxTransportException` if delivery fails, and the batch is retried on the next run.

```java
OutboxTransporter transporter = messages -> { /* send the batch to the station */ };

for (long stationId : stationIds) {
  scheduler.submit(new PollingOutboxPublisher(transactionExecutor, outboxRepository, transporter, 100, stationId));
}
```

Delivery is at least once, so the receiving side must handle a batch it has seen before. The transaction stays
open while sending, so set its timeout longer than the transporter's.

## 7. Receive into the inbox

Courier doesn't include the endpoint that receives a batch. In your endpoint, turn each delivered outbox row into
an `Inbox` row and save it:

```java
Inbox inbox = new Inbox();
inbox.setSourceId(sendingStationId);
inbox.setMessageId(outbox.getId());
inbox.setEventType(outbox.getEventType());
inbox.setPayload(outbox.getPayload());
inbox.setCreatedAt(outbox.getCreatedAt());
inbox.setReceivedAt(System.currentTimeMillis());

inboxRepository.saveAll(List.of(inbox));
```

`saveAll` skips rows that were already received (same `sourceId` and `messageId`) and returns the ones it stored,
so a batch that is delivered again can be saved again. Acknowledge the batch either way.

## 8. Apply inbox events

```java
scheduler.submit(new PollingInboxProcessor(
  transactionExecutor,
  inboxRepository,
  context.eventRegistry(),
  eventDeserializer,
  context.eventHandlerRegistry(),
  100,
  sourceStationId
));
```

Each message is applied in its own transaction with its handler. If a handler throws, that message is retried on
the next run, and later messages wait behind it so the order is kept.

## 9. Backfill a new station

The live outbox only carries future changes. To copy existing data to a station, backfill it.

Implement an `EventSource` that reads your data in pages:

```java
public record ProductCursor(long lastId) implements Cursor {}

public class ProductEventSource implements EventSource<ProductUpserted, ProductCursor> {
  @Override
  public EventBatch<ProductUpserted, ProductCursor> getNextBatch(BackfillJob job, @Nullable ProductCursor cursor, int limit) {
    long afterId = cursor != null ? cursor.lastId() : 0;
    List<Product> rows = productRepository.findAllAfterIdForShare(afterId, limit);
    List<ProductUpserted> events = rows.stream().map(ProductUpserted::from).toList();
    long lastId = rows.isEmpty() ? afterId : rows.getLast().id();
    return new EventBatch<>(events, new ProductCursor(lastId), rows.size() == limit);
  }

  @Override
  public Class<ProductCursor> getCursorClass() {
    return ProductCursor.class;
  }
}
```

- Page by a stable key (usually the ID). Return `hasMore = false` on the last batch.
- Read the rows with `FOR SHARE`, and the rows the events embed too. The runner calls the source in the transaction
  that writes the batch to the outbox, so a write to those rows either commits first and is copied, or waits and is
  sent after the copy.
- Return full-state events, the same ones live writes send (see section 5).
- Run the backfill at READ COMMITTED, so a batch sees every change committed before it locked the step.
- Provide a `CursorCodec` that turns a cursor into the stored checkpoint string and back.

Register the sources, plan the order of the steps, create the job, and run it:

```java
BackfillPlan plan = BackfillPlan.planner()
  .addEvent(CategoryUpserted.class)
  .addEvent(ProductUpserted.class, CategoryUpserted.class)
  .plan();

BackfillJobService backfillJobService = new BackfillJobService(
  transactionExecutor,
  replicationGate,
  backfillJobRepository,
  backfillJobStepRepository,
  context.eventRegistry()
);

BackfillJob job = backfillJobService.create(stationId, plan).job();

BackfillRegistry backfillRegistry = BackfillRegistry.builder(context.eventRegistry())
  .register(CategoryUpserted.class, categoryEventSource)
  .register(ProductUpserted.class, productEventSource)
  .build();

BackfillJobRunner runner = new BackfillJobRunner(
  backfillJobRepository,
  backfillJobStepRepository,
  context.eventRegistry(),
  backfillRegistry,
  transactionExecutor,
  eventSerializer,
  outboxRepository,
  cursorCodec,
  500
);

runner.run(job.getId());
```

Pass the event types an event depends on after it, such as `CategoryUpserted` for `ProductUpserted` whose rows point
at categories. The planner copies those first, in any order they are added. When events embed what they refer to,
the order does not affect the result, but listing dependencies still copies parents before the rows that use them.

A job can be created at any time, not only when a station is added, for example to copy a new event type to a station
that is already receiving changes. Creating it takes the gate exclusively, so call it in the same transaction that
records anything else the job depends on, such as a new station. It waits for the writes in progress to commit, and
every later write sees the job's pending steps.

## 10. Run it

Run `PollingOutboxPublisher`, `PollingInboxProcessor` and `BackfillJobRunner` from your own scheduler. Courier
doesn't schedule anything. They can run many times at once, from one server or several, and only one call sends
or applies each row. Call them outside a transaction: they open their own and throw if one is already open.
