package com.srilakshmikanthanp.courier.playground.product.replication.event;

import com.srilakshmikanthanp.courier.event.Event;

public record ProductDeleted(String sku) implements Event {
}
