package com.srilakshmikanthanp.courier.playground.replication.station;

public class StationAlreadyExistsException extends RuntimeException {
  public StationAlreadyExistsException(String name) {
    super("Station " + name + " already exists");
  }
}
