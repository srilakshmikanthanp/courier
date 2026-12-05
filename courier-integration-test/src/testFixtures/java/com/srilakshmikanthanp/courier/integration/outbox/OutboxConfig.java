package com.srilakshmikanthanp.courier.integration.outbox;

import com.srilakshmikanthanp.courier.crypto.PayloadCryptography;
import com.srilakshmikanthanp.courier.database.gate.ReplicationGate;
import com.srilakshmikanthanp.courier.database.transaction.TransactionExecutor;
import com.srilakshmikanthanp.courier.event.EventRegistry;
import com.srilakshmikanthanp.courier.event.EventSerializer;
import com.srilakshmikanthanp.courier.outbox.DefaultOutboxTransactionExecutor;
import com.srilakshmikanthanp.courier.outbox.OutboxRepository;
import com.srilakshmikanthanp.courier.outbox.OutboxTransactionExecutor;
import com.srilakshmikanthanp.courier.spring.outbox.OutboxJpaRepository;
import com.srilakshmikanthanp.courier.spring.outbox.OutboxSpringRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class OutboxConfig {
  @Bean
  OutboxRepository outboxRepository(OutboxJpaRepository jpa, TransactionTemplate transactionTemplate) {
    return new OutboxSpringRepository(jpa, transactionTemplate, PayloadCryptography.none());
  }

  @Bean
  OutboxTransactionExecutor outboxTransactionExecutor(
    OutboxRepository outboxRepository,
    TransactionExecutor transactionExecutor,
    ReplicationGate replicationGate,
    EventRegistry eventRegistry,
    EventSerializer eventSerializer
  ) {
    return new DefaultOutboxTransactionExecutor(outboxRepository, transactionExecutor, replicationGate, eventRegistry, eventSerializer);
  }

  @Bean
  TestOutboxPublisherFactory testOutboxPublisherFactory(TransactionExecutor transactionExecutor, OutboxRepository outboxRepository) {
    return new TestOutboxPublisherFactory(transactionExecutor, outboxRepository);
  }
}
