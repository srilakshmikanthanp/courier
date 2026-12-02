package com.srilakshmikanthanp.courier.playground.category.replication.event;

import com.srilakshmikanthanp.courier.event.Event;

public record CategoryDeleted(String code) implements Event {
}
