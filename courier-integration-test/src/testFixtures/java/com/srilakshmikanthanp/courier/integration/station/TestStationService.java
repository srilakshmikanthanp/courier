package com.srilakshmikanthanp.courier.integration.station;

import com.srilakshmikanthanp.courier.station.Station;
import com.srilakshmikanthanp.courier.station.StationRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TestStationService {
  private final StationRepository stationRepository;

  public Station create(String name) {
    Station station = new Station();
    station.setName(name);
    return stationRepository.save(station);
  }
}
