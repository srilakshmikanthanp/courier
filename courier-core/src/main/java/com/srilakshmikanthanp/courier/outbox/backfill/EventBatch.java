package com.srilakshmikanthanp.courier.outbox.backfill;

import com.srilakshmikanthanp.courier.event.Event;

import java.util.List;

public record EventBatch<T extends Event, C extends Cursor>(
  List<T> events,
  C cursor,
  boolean hasMore
) {
}
