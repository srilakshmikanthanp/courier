package com.srilakshmikanthanp.courier.playground.replication.inbox;

import com.srilakshmikanthanp.courier.crypto.PayloadCryptography;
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
  InboxRepository inboxRepository(
    InboxJpaRepository jpa,
    StationJpaRepository stationJpa,
    TransactionTemplate transactionTemplate,
    PayloadCryptography payloadCryptography
  ) {
    return new InboxSpringRepository(jpa, stationJpa, transactionTemplate, payloadCryptography);
  }
}
