package com.srilakshmikanthanp.courier.integration.user;

import com.srilakshmikanthanp.courier.event.Event;

public record TestUserCreatedEvent(long id, String name) implements Event {
  public static final String TYPE = "test.user.created";

  public static TestUserCreatedEvent of(TestUser user) {
    return new TestUserCreatedEvent(user.getId(), user.getName());
  }
}
