package com.srilakshmikanthanp.courier.integration.outbox;

import com.srilakshmikanthanp.courier.database.transaction.TransactionExecutor;
import com.srilakshmikanthanp.courier.outbox.OutboxPublisher;
import com.srilakshmikanthanp.courier.outbox.OutboxRepository;
import com.srilakshmikanthanp.courier.outbox.OutboxTransporter;
import com.srilakshmikanthanp.courier.outbox.PollingOutboxPublisher;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TestOutboxPublisherFactory {
  private static final int BATCH_SIZE = 2;

  private final TransactionExecutor transactionExecutor;
  private final OutboxRepository outboxRepository;

  public OutboxPublisher polling(long destinationId, OutboxTransporter outboxTransporter) {
    return new PollingOutboxPublisher(transactionExecutor, outboxRepository, outboxTransporter, BATCH_SIZE, destinationId);
  }
}
