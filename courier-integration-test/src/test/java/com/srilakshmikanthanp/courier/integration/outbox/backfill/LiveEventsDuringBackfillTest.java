package com.srilakshmikanthanp.courier.integration.outbox.backfill;

import com.srilakshmikanthanp.courier.event.EventSerializer;
import com.srilakshmikanthanp.courier.integration.IntegrationTest;
import com.srilakshmikanthanp.courier.integration.station.TestStationService;
import com.srilakshmikanthanp.courier.integration.user.TestUser;
import com.srilakshmikanthanp.courier.integration.user.TestUserConfig;
import com.srilakshmikanthanp.courier.integration.user.TestUserCreatedEvent;
import com.srilakshmikanthanp.courier.integration.user.TestUserRenamedEvent;
import com.srilakshmikanthanp.courier.integration.user.TestUserService;
import com.srilakshmikanthanp.courier.outbox.Outbox;
import com.srilakshmikanthanp.courier.outbox.OutboxRepository;
import com.srilakshmikanthanp.courier.outbox.backfill.BackfillJob;
import com.srilakshmikanthanp.courier.outbox.backfill.BackfillJobRunner;
import com.srilakshmikanthanp.courier.outbox.backfill.BackfillJobService;
import com.srilakshmikanthanp.courier.outbox.backfill.BackfillPlan;
import com.srilakshmikanthanp.courier.station.Station;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@IntegrationTest(TestUserConfig.class)
class LiveEventsDuringBackfillTest {
  @Autowired
  private EventSerializer eventSerializer;

  @Autowired
  private TestStationService testStationService;

  @Autowired
  private TestUserService testUserService;

  @Autowired
  private BackfillJobService backfillJobService;

  @Autowired
  private OutboxRepository outboxRepository;

  @Autowired
  private BackfillJobRunner backfillJobRunner;

  @Test
  void shouldSendLiveEventsForRowsTheCopyHasNotReached() {
    Station station = testStationService.create("station");
    TestUser first = testUserService.create("alice");
    TestUser second = testUserService.create("bob");
    TestUser third = testUserService.create("carol");
    BackfillPlan plan = BackfillPlan.planner().addEvent(TestUserCreatedEvent.class).plan();
    BackfillJob job = backfillJobService.create(station.getId(), plan).job();

    backfillJobRunner.runNextBatch(job);
    TestUser renamed = testUserService.renameAndBroadcast(third.getId(), "caroline", station.getId());
    List<Outbox> rows = outboxRepository.findUnpublished(station.getId(), 10);

    List<String> expectedPayloads = List.of(
      eventSerializer.serialize(TestUserCreatedEvent.of(first)),
      eventSerializer.serialize(TestUserCreatedEvent.of(second)),
      eventSerializer.serialize(TestUserRenamedEvent.of(renamed))
    );

    assertEquals(expectedPayloads, rows.stream().map(Outbox::getPayload).toList());
  }

  @Test
  void shouldSendLiveEventsForRowsTheCopyHasPassed() {
    Station station = testStationService.create("station");
    TestUser first = testUserService.create("alice");
    TestUser second = testUserService.create("bob");
    testUserService.create("carol");
    BackfillPlan plan = BackfillPlan.planner().addEvent(TestUserCreatedEvent.class).plan();
    BackfillJob job = backfillJobService.create(station.getId(), plan).job();

    backfillJobRunner.runNextBatch(job);
    TestUser renamed = testUserService.renameAndBroadcast(first.getId(), "alicia", station.getId());
    List<Outbox> rows = outboxRepository.findUnpublished(station.getId(), 10);

    List<String> expectedPayloads = List.of(
      eventSerializer.serialize(TestUserCreatedEvent.of(first)),
      eventSerializer.serialize(TestUserCreatedEvent.of(second)),
      eventSerializer.serialize(TestUserRenamedEvent.of(renamed))
    );

    assertEquals(expectedPayloads, rows.stream().map(Outbox::getPayload).toList());
  }
}
