package com.srilakshmikanthanp.courier.outbox;

import java.util.List;

public record OutboxTransactionResult<R>(
  R result,
  List<Outbox> outbox
) {
}
