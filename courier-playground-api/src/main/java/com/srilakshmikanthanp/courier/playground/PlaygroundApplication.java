package com.srilakshmikanthanp.courier.playground;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
@EntityScan({"com.srilakshmikanthanp.courier.spring", "com.srilakshmikanthanp.courier.playground"})
@EnableJpaRepositories({"com.srilakshmikanthanp.courier.spring", "com.srilakshmikanthanp.courier.playground"})
public class PlaygroundApplication {
  public static void main(String[] args) {
    SpringApplication.run(PlaygroundApplication.class, args);
  }
}
