package com.srilakshmikanthanp.courier.playground.simulation.failingevents;

import com.srilakshmikanthanp.courier.event.Event;
import com.srilakshmikanthanp.courier.event.EventHandlerRegistry;
import com.srilakshmikanthanp.courier.event.EventHandlerRegistryBuilder;
import com.srilakshmikanthanp.courier.event.EventRegistry;
import com.srilakshmikanthanp.courier.playground.replication.Slave;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Slave
@Component
@RequiredArgsConstructor
public class FailingEventHandlers {
  private final EventRegistry eventRegistry;
  private final FailingEvents failingEvents;

  private <E extends Event> void register(EventHandlerRegistryBuilder builder, EventHandlerRegistry handlers, String eventType, Class<E> eventClass) {
    handlers.findEventHandlerByEventClass(eventClass).ifPresent(handler ->
      builder.registerEventHandler(eventClass, new FailingEventHandler<>(failingEvents, eventType, handler))
    );
  }

  public EventHandlerRegistry wrap(EventHandlerRegistry handlers) {
    EventHandlerRegistryBuilder builder = EventHandlerRegistry.builder();

    for (String eventType : eventRegistry.getEventTypes()) {
      register(builder, handlers, eventType, eventRegistry.getEventClassByEventType(eventType));
    }

    return builder.build();
  }
}
