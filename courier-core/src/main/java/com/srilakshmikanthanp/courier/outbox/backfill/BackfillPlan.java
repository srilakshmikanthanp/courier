package com.srilakshmikanthanp.courier.outbox.backfill;

import com.srilakshmikanthanp.courier.event.Event;

import java.util.List;

public record BackfillPlan(List<Class<? extends Event>> orderedEvents) {
  public static BackfillPlanner planner() {
    return new BackfillPlanner();
  }
}
