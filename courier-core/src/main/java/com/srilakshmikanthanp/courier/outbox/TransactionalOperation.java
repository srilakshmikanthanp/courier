package com.srilakshmikanthanp.courier.outbox;

import com.srilakshmikanthanp.courier.event.Event;

@FunctionalInterface
public interface TransactionalOperation<R, E extends Event> {
  TransactionalOperationResult<R, E> execute();
}
