package com.srilakshmikanthanp.replica.outbox.backfill;

import com.srilakshmikanthanp.replica.event.Event;

public interface EventSource<T extends Event, C extends Cursor> {
  /**
   * Get the next batch of events from the event source.
   *
   * <p>Called inside the transaction that writes the batch to the outbox, after the step is locked. Read the rows
   * with {@code FOR SHARE}, and the rows the events embed too, so a write to them either commits before the read and
   * is included, or waits until the batch commits and is sent after it.</p>
   *
   * <p>Return events that carry each row's full current state, so applying one creates or overwrites the row at the
   * destination. Live events for the same rows may arrive before or after the copy.</p>
   *
   * @param job    The backfill job being run. Modules keep their own job parameters in their own table, keyed by the job ID.
   * @param cursor The cursor indicating the position to start fetching events from, will be null for the first batch.
   * @param limit  The maximum number of events to fetch.
   * @return An EventBatch containing the fetched events and the updated cursor.
   */
  EventBatch<T, C> getNextBatch(BackfillJob job, C cursor, int limit);

  /**
   * Get the class of the cursor used by this event source.
   *
   * @return The class of the cursor used by this event source.
   */
  Class<C> getCursorClass();
}
