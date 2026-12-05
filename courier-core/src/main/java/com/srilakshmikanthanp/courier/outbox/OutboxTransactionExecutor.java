package com.srilakshmikanthanp.courier.outbox;

import com.srilakshmikanthanp.courier.event.Event;

public interface OutboxTransactionExecutor {
  <R, E extends Event> OutboxTransactionResult<R> execute(TransactionalOperation<R, E> operation);
}
