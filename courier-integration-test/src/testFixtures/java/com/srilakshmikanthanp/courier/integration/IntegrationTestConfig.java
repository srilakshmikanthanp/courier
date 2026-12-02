package com.srilakshmikanthanp.courier.integration;

import com.srilakshmikanthanp.courier.integration.database.DatabaseConfig;
import com.srilakshmikanthanp.courier.integration.event.EventConfig;
import com.srilakshmikanthanp.courier.integration.inbox.InboxConfig;
import com.srilakshmikanthanp.courier.integration.outbox.OutboxConfig;
import com.srilakshmikanthanp.courier.integration.outbox.backfill.BackfillConfig;
import com.srilakshmikanthanp.courier.integration.station.StationConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({DatabaseConfig.class, EventConfig.class, StationConfig.class, OutboxConfig.class, BackfillConfig.class, InboxConfig.class})
public class IntegrationTestConfig {
}
