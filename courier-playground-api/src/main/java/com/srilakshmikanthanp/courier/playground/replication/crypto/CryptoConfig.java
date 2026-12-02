package com.srilakshmikanthanp.courier.playground.replication.crypto;

import com.srilakshmikanthanp.courier.crypto.PayloadCryptography;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CryptoConfig {
  @Bean
  PayloadCryptography payloadCryptography() {
    return PayloadCryptography.none();
  }
}
