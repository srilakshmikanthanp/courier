package com.srilakshmikanthanp.courier.spring.outbox.backfill;

import com.srilakshmikanthanp.courier.spring.CourierTables;
import com.srilakshmikanthanp.courier.spring.station.StationEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity(name = "CourierBackfillJob")
@Table(
  name = CourierTables.BACKFILL_JOB,
  indexes = @Index(columnList = "DESTINATION_ID")
)
@Getter
@Setter
public class BackfillJobEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "ID", nullable = false)
  private long id;

  @Column(name = "DESTINATION_ID", nullable = false)
  private long destinationId;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  @ManyToOne
  @JoinColumn(name = "DESTINATION_ID", insertable = false, updatable = false)
  private StationEntity destination;
}
