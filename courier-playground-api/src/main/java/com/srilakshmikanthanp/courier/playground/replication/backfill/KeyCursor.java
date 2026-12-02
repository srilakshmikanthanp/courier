package com.srilakshmikanthanp.courier.playground.replication.backfill;

import com.srilakshmikanthanp.courier.outbox.backfill.Cursor;

public record KeyCursor(String last) implements Cursor {
}
