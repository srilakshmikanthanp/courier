package com.srilakshmikanthanp.courier.playground.simulation.failingevents;

import java.util.Set;

public record FailingEventsRequestDto(Set<String> failingEventTypes) {
}
