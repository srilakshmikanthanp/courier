package com.srilakshmikanthanp.courier.playground.replication.database.transaction;

import com.srilakshmikanthanp.courier.database.transaction.TransactionExecutor;
import com.srilakshmikanthanp.courier.spring.database.transaction.SpringTransactionExecutor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class TransactionConfig {
  @Bean
  TransactionExecutor transactionExecutor(PlatformTransactionManager transactionManager) {
    return new SpringTransactionExecutor(transactionManager);
  }
}
