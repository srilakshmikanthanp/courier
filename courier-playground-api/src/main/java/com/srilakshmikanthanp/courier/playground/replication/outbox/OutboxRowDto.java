package com.srilakshmikanthanp.courier.playground.replication.outbox;

public record OutboxRowDto(long id, String destination, String eventType, String payload, long createdAt,
                           Long publishedAt) {
}
