package com.srilakshmikanthanp.courier.playground.replication.backfill;

import com.srilakshmikanthanp.courier.spring.outbox.backfill.BackfillJobEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface BackfillJobEntityRepository extends Repository<BackfillJobEntity, Long> {
  @Modifying
  @Query("DELETE FROM CourierBackfillJob j WHERE j.destinationId = :destinationId")
  void deleteByDestinationId(@Param("destinationId") long destinationId);
}
