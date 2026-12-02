package com.srilakshmikanthanp.courier.spring.station;

import com.srilakshmikanthanp.courier.spring.CourierTables;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity(name = "CourierStation")
@Table(
  name = CourierTables.STATION,
  uniqueConstraints = @UniqueConstraint(columnNames = "NAME")
)
@Getter
@Setter
public class StationEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "ID", nullable = false)
  private long id;

  @Column(name = "NAME", nullable = false, length = 255)
  private String name;
}
