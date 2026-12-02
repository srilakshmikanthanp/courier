package com.srilakshmikanthanp.courier.integration.inbox;

import com.srilakshmikanthanp.courier.event.Event;
import com.srilakshmikanthanp.courier.event.EventHandler;

public interface TestEventHandler<E extends Event> extends EventHandler<E> {
  Class<E> getEventClass();
}
