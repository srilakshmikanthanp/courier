package com.srilakshmikanthanp.courier.playground.replication.database.gate;

import com.srilakshmikanthanp.courier.database.gate.ReplicationGate;
import com.srilakshmikanthanp.courier.playground.replication.Master;
import com.srilakshmikanthanp.courier.spring.database.gate.GateJpaRepository;
import com.srilakshmikanthanp.courier.spring.database.gate.SpringReplicationGate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GateConfig {
  @Master
  @Bean
  ReplicationGate replicationGate(GateJpaRepository jpa) {
    return new SpringReplicationGate(jpa);
  }
}
