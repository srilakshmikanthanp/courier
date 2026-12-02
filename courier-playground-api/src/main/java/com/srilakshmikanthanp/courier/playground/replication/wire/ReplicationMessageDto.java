package com.srilakshmikanthanp.courier.playground.replication.wire;

public record ReplicationMessageDto(long id, String eventType, String payload, long createdAt) {
}
