package com.srilakshmikanthanp.courier.outbox.backfill;

import java.util.List;

public record BackfillJobCreateResult(BackfillJob job, List<BackfillJobStep> steps) {
}
