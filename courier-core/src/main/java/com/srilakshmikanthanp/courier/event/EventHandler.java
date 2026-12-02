package com.srilakshmikanthanp.courier.event;

@FunctionalInterface
public interface EventHandler<E extends Event> {
  void handle(E event);
}
