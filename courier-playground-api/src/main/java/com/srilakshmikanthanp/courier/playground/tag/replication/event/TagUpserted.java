package com.srilakshmikanthanp.courier.playground.tag.replication.event;

import com.srilakshmikanthanp.courier.event.Event;

public record TagUpserted(String name) implements Event {
}
