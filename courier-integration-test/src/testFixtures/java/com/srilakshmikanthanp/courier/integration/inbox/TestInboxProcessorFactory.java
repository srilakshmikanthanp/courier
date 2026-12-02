package com.srilakshmikanthanp.courier.integration.inbox;

import com.srilakshmikanthanp.courier.database.transaction.TransactionExecutor;
import com.srilakshmikanthanp.courier.event.Event;
import com.srilakshmikanthanp.courier.event.EventDeserializer;
import com.srilakshmikanthanp.courier.event.EventHandlerRegistry;
import com.srilakshmikanthanp.courier.event.EventHandlerRegistryBuilder;
import com.srilakshmikanthanp.courier.event.EventRegistry;
import com.srilakshmikanthanp.courier.inbox.InboxProcessor;
import com.srilakshmikanthanp.courier.inbox.InboxRepository;
import com.srilakshmikanthanp.courier.inbox.PollingInboxProcessor;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@RequiredArgsConstructor
public class TestInboxProcessorFactory {
  private static final int BATCH_SIZE = 2;

  private final TransactionExecutor transactionExecutor;
  private final InboxRepository inboxRepository;
  private final EventRegistry eventRegistry;
  private final EventDeserializer eventDeserializer;

  private static <E extends Event> void register(EventHandlerRegistryBuilder builder, TestEventHandler<E> handler) {
    builder.registerEventHandler(handler.getEventClass(), handler);
  }

  private static EventHandlerRegistry registry(TestEventHandler<?>... handlers) {
    EventHandlerRegistryBuilder builder = EventHandlerRegistry.builder();
    Arrays.stream(handlers).forEach(handler -> register(builder, handler));
    return builder.build();
  }

  public InboxProcessor polling(long sourceId, TestEventHandler<?>... handlers) {
    return new PollingInboxProcessor(transactionExecutor, inboxRepository, eventRegistry, eventDeserializer, registry(handlers), BATCH_SIZE, sourceId);
  }
}
