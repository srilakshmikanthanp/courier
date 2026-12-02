package com.srilakshmikanthanp.courier.event;

public class EventException extends RuntimeException {
  public EventException(String message, Throwable cause) {
    super(message, cause);
  }

  public EventException(String message) {
    super(message);
  }
}
