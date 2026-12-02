package com.srilakshmikanthanp.courier.playground.replication.backfill;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.srilakshmikanthanp.courier.database.transaction.TransactionExecutor;
import com.srilakshmikanthanp.courier.database.gate.ReplicationGate;
import com.srilakshmikanthanp.courier.event.EventRegistry;
import com.srilakshmikanthanp.courier.event.EventSerializer;
import com.srilakshmikanthanp.courier.outbox.OutboxRepository;
import com.srilakshmikanthanp.courier.outbox.backfill.*;
import com.srilakshmikanthanp.courier.playground.category.replication.CategoryEventSource;
import com.srilakshmikanthanp.courier.playground.category.replication.event.CategoryUpserted;
import com.srilakshmikanthanp.courier.playground.product.replication.ProductEventSource;
import com.srilakshmikanthanp.courier.playground.product.replication.event.ProductUpserted;
import com.srilakshmikanthanp.courier.playground.replication.Master;
import com.srilakshmikanthanp.courier.playground.replication.ReplicationProperties;
import com.srilakshmikanthanp.courier.playground.tag.replication.TagEventSource;
import com.srilakshmikanthanp.courier.playground.tag.replication.event.TagUpserted;
import com.srilakshmikanthanp.courier.spring.outbox.backfill.BackfillJobJpaRepository;
import com.srilakshmikanthanp.courier.spring.outbox.backfill.BackfillJobSpringRepository;
import com.srilakshmikanthanp.courier.spring.outbox.backfill.BackfillJobStepJpaRepository;
import com.srilakshmikanthanp.courier.spring.outbox.backfill.BackfillJobStepSpringRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class BackfillConfig {
  @Master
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

  @Master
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

  @Master
  @Bean
  BackfillPlan backfillPlan() {
    return BackfillPlan.planner()
      .addEvent(CategoryUpserted.class)
      .addEvent(TagUpserted.class)
      .addEvent(ProductUpserted.class, CategoryUpserted.class, TagUpserted.class)
      .plan();
  }

  @Master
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

  @Master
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
