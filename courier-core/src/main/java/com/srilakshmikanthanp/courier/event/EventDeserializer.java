package com.srilakshmikanthanp.courier.event;

public interface EventDeserializer {
  <T extends Event> T deserialize(String payload, Class<T> clazz);
}
