package com.srilakshmikanthanp.courier.playground.category.replication.event;

import com.srilakshmikanthanp.courier.event.Event;

public record CategoryUpserted(String code, String name) implements Event {
}
