package com.srilakshmikanthanp.replica.outbox.backfill;

import java.util.List;
import java.util.Optional;

public interface BackfillJobStepRepository {
  /**
   * Locks the step exclusively until the transaction ends and returns it as stored. The backfill runner calls it before
   * reading a batch, so no write can decide against the step's checkpoint while the batch reads rows and moves it.
   * Must be called inside a transaction.
   *
   * @return empty if the step does not exist
   */
  Optional<BackfillJobStep> findStepForUpdate(long stepId);

  /**
   * Moves the step to a new checkpoint (and completes it when asked), only if it is still at the checkpoint the
   * given step holds and not yet completed. The update locks the row until the transaction ends.
   *
   * @return false if the step has moved on
   */
  boolean advance(BackfillJobStep step, String checkpoint, boolean completed);

  /**
   * @return all steps of the job
   */
  List<BackfillJobStep> getAllByJobId(long jobId);

  /**
   * Inserts the steps and sets each one's generated ID.
   */
  List<BackfillJobStep> saveAll(List<BackfillJobStep> steps);
}
