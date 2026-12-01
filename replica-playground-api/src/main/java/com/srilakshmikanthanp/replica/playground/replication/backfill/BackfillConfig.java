package com.srilakshmikanthanp.replica.playground.replication.backfill;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.srilakshmikanthanp.replica.database.transaction.TransactionExecutor;
import com.srilakshmikanthanp.replica.database.gate.ReplicationGate;
import com.srilakshmikanthanp.replica.event.EventRegistry;
import com.srilakshmikanthanp.replica.event.EventSerializer;
import com.srilakshmikanthanp.replica.outbox.OutboxRepository;
import com.srilakshmikanthanp.replica.outbox.backfill.*;
import com.srilakshmikanthanp.replica.playground.category.replication.CategoryEventSource;
import com.srilakshmikanthanp.replica.playground.category.replication.event.CategoryUpserted;
import com.srilakshmikanthanp.replica.playground.product.replication.ProductEventSource;
import com.srilakshmikanthanp.replica.playground.product.replication.event.ProductUpserted;
import com.srilakshmikanthanp.replica.playground.replication.Master;
import com.srilakshmikanthanp.replica.playground.replication.ReplicationProperties;
import com.srilakshmikanthanp.replica.playground.tag.replication.TagEventSource;
import com.srilakshmikanthanp.replica.playground.tag.replication.event.TagUpserted;
import com.srilakshmikanthanp.replica.spring.outbox.backfill.BackfillJobJpaRepository;
import com.srilakshmikanthanp.replica.spring.outbox.backfill.BackfillJobSpringRepository;
import com.srilakshmikanthanp.replica.spring.outbox.backfill.BackfillJobStepJpaRepository;
import com.srilakshmikanthanp.replica.spring.outbox.backfill.BackfillJobStepSpringRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;

@Master
@Configuration
public class BackfillConfig {
  @Bean
  JsonCursorCodec jsonCursorCodec(ObjectMapper objectMapper) {
    return new JsonCursorCodec(objectMapper);
  }

  @Bean
  BackfillJobRepository backfillJobRepository(BackfillJobJpaRepository jpa, TransactionTemplate transactionTemplate) {
    return new BackfillJobSpringRepository(jpa, transactionTemplate);
  }

  @Bean
  BackfillJobStepRepository backfillJobStepRepository(BackfillJobStepJpaRepository jpa, TransactionTemplate transactionTemplate) {
    return new BackfillJobStepSpringRepository(jpa, transactionTemplate);
  }

  @Bean
  BackfillRegistry backfillRegistry(
    CategoryEventSource categoryEventSource,
    TagEventSource tagEventSource,
    ProductEventSource productEventSource,
    EventRegistry eventRegistry
  ) {
    return BackfillRegistry.builder(eventRegistry)
      .register(CategoryUpserted.class, categoryEventSource)
      .register(TagUpserted.class, tagEventSource)
      .register(ProductUpserted.class, productEventSource)
      .build();
  }

  @Bean
  BackfillPlan backfillPlan() {
    return BackfillPlan.planner()
      .addEvent(CategoryUpserted.class)
      .addEvent(TagUpserted.class)
      .addEvent(ProductUpserted.class, CategoryUpserted.class, TagUpserted.class)
      .plan();
  }

  @Bean
  BackfillJobService backfillJobService(
    TransactionExecutor transactionExecutor,
    ReplicationGate replicationGate,
    BackfillJobRepository jobs,
    BackfillJobStepRepository steps,
    EventRegistry eventRegistry
  ) {
    return new BackfillJobService(transactionExecutor, replicationGate, jobs, steps, eventRegistry);
  }

  @Bean
  BackfillJobRunner backfillJobRunner(
    BackfillJobRepository jobs,
    BackfillJobStepRepository steps,
    EventRegistry eventRegistry,
    BackfillRegistry backfillRegistry,
    TransactionExecutor transactionExecutor,
    EventSerializer eventSerializer,
    OutboxRepository outboxRepository,
    CursorCodec cursorCodec,
    ReplicationProperties properties
  ) {
    return new BackfillJobRunner(
      jobs,
      steps,
      eventRegistry,
      backfillRegistry,
      transactionExecutor,
      eventSerializer,
      outboxRepository,
      cursorCodec,
      properties.getBatchSize()
    );
  }
}
