package com.srilakshmikanthanp.courier.integration.user;

import com.srilakshmikanthanp.courier.integration.IntegrationTestConfig;
import com.srilakshmikanthanp.courier.event.EventRegistry;
import com.srilakshmikanthanp.courier.outbox.OutboxTransactionExecutor;
import com.srilakshmikanthanp.courier.outbox.backfill.BackfillRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(IntegrationTestConfig.class)
public class TestUserConfig {
  @Bean
  TestUserModule testUserModule() {
    return new TestUserModule();
  }

  @Bean
  TestUserService testUserService(TestUserJpaRepository testUserJpaRepository, OutboxTransactionExecutor outboxTransactionExecutor) {
    return new TestUserService(testUserJpaRepository, outboxTransactionExecutor);
  }

  @Bean
  TestUserEventSource testUserEventSource(TestUserJpaRepository testUserJpaRepository) {
    return new TestUserEventSource(testUserJpaRepository);
  }

  @Bean
  TestUserCreatedHandler testUserCreatedHandler(TestReplicaUserJpaRepository testReplicaUserJpaRepository) {
    return new TestUserCreatedHandler(testReplicaUserJpaRepository);
  }

  @Bean
  TestUserRenamedHandler testUserRenamedHandler(TestReplicaUserJpaRepository testReplicaUserJpaRepository) {
    return new TestUserRenamedHandler(testReplicaUserJpaRepository);
  }

  @Bean
  BackfillRegistry backfillRegistry(EventRegistry eventRegistry, TestUserEventSource testUserEventSource) {
    return BackfillRegistry.builder(eventRegistry)
      .register(TestUserCreatedEvent.class, testUserEventSource)
      .build();
  }
}
