package com.srilakshmikanthanp.courier.integration.user;

import com.srilakshmikanthanp.courier.event.EventHandlerRegistry;
import com.srilakshmikanthanp.courier.event.EventModule;
import com.srilakshmikanthanp.courier.event.EventRegistry;

public class TestUserModule implements EventModule {
  @Override
  public EventRegistry eventRegistry() {
    return EventRegistry.builder()
      .registerEvent(TestUserCreatedEvent.TYPE, TestUserCreatedEvent.class)
      .registerEvent(TestUserRenamedEvent.TYPE, TestUserRenamedEvent.class)
      .build();
  }

  @Override
  public EventHandlerRegistry eventHandlerRegistry() {
    return EventHandlerRegistry.builder().build();
  }
}
