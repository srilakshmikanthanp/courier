package com.srilakshmikanthanp.courier.outbox;

import com.srilakshmikanthanp.courier.database.gate.ReplicationGate;
import com.srilakshmikanthanp.courier.database.transaction.TransactionExecutor;
import com.srilakshmikanthanp.courier.event.Event;
import com.srilakshmikanthanp.courier.event.EventRegistry;
import com.srilakshmikanthanp.courier.event.EventSerializer;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class DefaultOutboxTransactionExecutor implements OutboxTransactionExecutor {
  private final OutboxRepository outboxRepository;
  private final TransactionExecutor transactionExecutor;
  private final ReplicationGate replicationGate;
  private final EventRegistry eventRegistry;
  private final EventSerializer eventSerializer;

  @Override
  public <R, E extends Event> OutboxTransactionResult<R> execute(
    TransactionalOperation<R, E> operation
  ) {
    return transactionExecutor.executeInNewTransaction(() -> {
      List<Outbox> outboxes = new ArrayList<>();

      replicationGate.enterShared();

      var result = operation.execute();

      for (Map.Entry<Long, E> entry : result.eventsByDestination().entrySet()) {
        E event = entry.getValue();
        Outbox outbox = new Outbox();
        outbox.setEventType(eventRegistry.getEventTypeByEventClass(event.getClass()));
        outbox.setPayload(eventSerializer.serialize(event));
        outbox.setDestinationId(entry.getKey());
        outboxes.add(outbox);
      }

      if (!outboxes.isEmpty()) {
        outboxRepository.saveAll(outboxes);
      }

      return new OutboxTransactionResult<>(
        result.result(),
        outboxes
      );
    });
  }
}
