package com.srilakshmikanthanp.courier.integration.outbox;

import com.srilakshmikanthanp.courier.database.transaction.TransactionExecutor;
import com.srilakshmikanthanp.courier.event.EventSerializer;
import com.srilakshmikanthanp.courier.integration.IntegrationTest;
import com.srilakshmikanthanp.courier.integration.station.TestStationService;
import com.srilakshmikanthanp.courier.integration.user.TestUser;
import com.srilakshmikanthanp.courier.integration.user.TestUserConfig;
import com.srilakshmikanthanp.courier.integration.user.TestUserCreatedEvent;
import com.srilakshmikanthanp.courier.integration.user.TestUserService;
import com.srilakshmikanthanp.courier.outbox.Outbox;
import com.srilakshmikanthanp.courier.outbox.OutboxRepository;
import com.srilakshmikanthanp.courier.station.Station;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@IntegrationTest(TestUserConfig.class)
class OutboxTransactionExecutorTest {
  @Autowired
  private EventSerializer eventSerializer;

  @Autowired
  private TestStationService testStationService;

  @Autowired
  private TestUserService testUserService;

  @Autowired
  private OutboxRepository outboxRepository;

  @Autowired
  private TransactionExecutor transactionExecutor;

  @Test
  void shouldWriteOneRowForEachDestination() {
    Station stationOne = testStationService.create("stationOne");
    Station stationTwo = testStationService.create("stationTwo");

    testUserService.createAndBroadcast("alice", stationOne.getId(), stationTwo.getId());

    assertEquals(1, outboxRepository.findUnpublished(stationOne.getId(), 10).size());
    assertEquals(1, outboxRepository.findUnpublished(stationTwo.getId(), 10).size());
  }

  @Test
  void shouldStoreEventTypeAndPayload() {
    Station station = testStationService.create("station");

    TestUser user = testUserService.createAndBroadcast("bob", station.getId());

    Outbox row = outboxRepository.findUnpublished(station.getId(), 10).getFirst();
    assertEquals(TestUserCreatedEvent.TYPE, row.getEventType());
    assertEquals(eventSerializer.serialize(TestUserCreatedEvent.of(user)), row.getPayload());
  }

  @Test
  void shouldThrowWhenTransactionIsAlreadyOpen() {
    Station station = testStationService.create("station");

    transactionExecutor.run(() -> assertThrows(IllegalStateException.class, () -> testUserService.createAndBroadcast("carol", station.getId())));

    assertTrue(outboxRepository.findUnpublished(station.getId(), 10).isEmpty());
  }
}
