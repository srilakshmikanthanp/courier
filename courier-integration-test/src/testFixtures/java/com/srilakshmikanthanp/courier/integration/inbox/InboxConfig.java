package com.srilakshmikanthanp.courier.integration.inbox;

import com.srilakshmikanthanp.courier.crypto.PayloadCryptography;
import com.srilakshmikanthanp.courier.database.transaction.TransactionExecutor;
import com.srilakshmikanthanp.courier.event.EventDeserializer;
import com.srilakshmikanthanp.courier.event.EventRegistry;
import com.srilakshmikanthanp.courier.event.EventSerializer;
import com.srilakshmikanthanp.courier.inbox.InboxRepository;
import com.srilakshmikanthanp.courier.spring.inbox.InboxJpaRepository;
import com.srilakshmikanthanp.courier.spring.inbox.InboxSpringRepository;
import com.srilakshmikanthanp.courier.spring.station.StationJpaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class InboxConfig {
  @Bean
  InboxRepository inboxRepository(InboxJpaRepository jpa, StationJpaRepository stationJpa, TransactionTemplate transactionTemplate) {
    return new InboxSpringRepository(jpa, stationJpa, transactionTemplate, PayloadCryptography.none());
  }

  @Bean
  TestInboxService testInboxService(InboxRepository inboxRepository, EventRegistry eventRegistry, EventSerializer eventSerializer) {
    return new TestInboxService(inboxRepository, eventRegistry, eventSerializer);
  }

  @Bean
  TestInboxProcessorFactory testInboxProcessorFactory(
    TransactionExecutor transactionExecutor,
    InboxRepository inboxRepository,
    EventRegistry eventRegistry,
    EventDeserializer eventDeserializer
  ) {
    return new TestInboxProcessorFactory(transactionExecutor, inboxRepository, eventRegistry, eventDeserializer);
  }
}
