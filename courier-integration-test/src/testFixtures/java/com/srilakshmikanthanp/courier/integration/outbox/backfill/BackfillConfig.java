package com.srilakshmikanthanp.courier.integration.outbox.backfill;

import com.srilakshmikanthanp.courier.database.gate.ReplicationGate;
import com.srilakshmikanthanp.courier.database.transaction.TransactionExecutor;
import com.srilakshmikanthanp.courier.event.EventRegistry;
import com.srilakshmikanthanp.courier.event.EventSerializer;
import com.srilakshmikanthanp.courier.outbox.OutboxRepository;
import com.srilakshmikanthanp.courier.outbox.backfill.BackfillJobRunner;
import com.srilakshmikanthanp.courier.outbox.backfill.BackfillRegistry;
import com.srilakshmikanthanp.courier.outbox.backfill.CursorCodec;
import com.srilakshmikanthanp.courier.outbox.backfill.BackfillJobRepository;
import com.srilakshmikanthanp.courier.outbox.backfill.BackfillJobService;
import com.srilakshmikanthanp.courier.outbox.backfill.BackfillJobStepRepository;
import com.srilakshmikanthanp.courier.spring.outbox.backfill.BackfillJobJpaRepository;
import com.srilakshmikanthanp.courier.spring.outbox.backfill.BackfillJobSpringRepository;
import com.srilakshmikanthanp.courier.spring.outbox.backfill.BackfillJobStepJpaRepository;
import com.srilakshmikanthanp.courier.spring.outbox.backfill.BackfillJobStepSpringRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class BackfillConfig {
  @Bean
  BackfillJobRepository backfillJobRepository(BackfillJobJpaRepository jpa, TransactionTemplate transactionTemplate) {
    return new BackfillJobSpringRepository(jpa, transactionTemplate);
  }

  @Bean
  BackfillJobStepRepository backfillJobStepRepository(BackfillJobStepJpaRepository jpa, TransactionTemplate transactionTemplate) {
    return new BackfillJobStepSpringRepository(jpa, transactionTemplate);
  }

  @Bean
  BackfillJobService backfillJobService(
    TransactionExecutor transactionExecutor,
    ReplicationGate replicationGate,
    BackfillJobRepository backfillJobRepository,
    BackfillJobStepRepository backfillJobStepRepository,
    EventRegistry eventRegistry
  ) {
    return new BackfillJobService(transactionExecutor, replicationGate, backfillJobRepository, backfillJobStepRepository, eventRegistry);
  }

  @Bean
  CursorCodec cursorCodec() {
    return new JsonCursorCodec();
  }

  @Bean
  BackfillJobRunner backfillJobRunner(
    BackfillJobRepository backfillJobRepository,
    BackfillJobStepRepository backfillJobStepRepository,
    EventRegistry eventRegistry,
    BackfillRegistry backfillRegistry,
    TransactionExecutor transactionExecutor,
    EventSerializer eventSerializer,
    OutboxRepository outboxRepository,
    CursorCodec cursorCodec
  ) {
    return new BackfillJobRunner(
      backfillJobRepository,
      backfillJobStepRepository,
      eventRegistry,
      backfillRegistry,
      transactionExecutor,
      eventSerializer,
      outboxRepository,
      cursorCodec,
      2
    );
  }
}
