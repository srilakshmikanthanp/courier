package com.srilakshmikanthanp.courier.integration.user;

import com.srilakshmikanthanp.courier.outbox.backfill.Cursor;

public record TestUserIdCursor(long lastId) implements Cursor {
}
