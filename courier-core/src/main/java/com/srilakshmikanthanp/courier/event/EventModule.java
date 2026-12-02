package com.srilakshmikanthanp.courier.event;

public interface EventModule {
  EventHandlerRegistry eventHandlerRegistry();

  EventRegistry eventRegistry();
}
