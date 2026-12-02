package com.srilakshmikanthanp.courier.playground.replication.database.lock;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Locks rows that an event embeds, shared and until the transaction ends, and reads them again under the lock. A
 * write to such a row then commits before this read, or waits until this transaction commits, so the embedded copy
 * is never older than the row's own events before it.
 */
@Component
@RequiredArgsConstructor
public class ShareLock {
  private final EntityManager entityManager;

  public <T> T lock(T entity) {
    entityManager.refresh(entity, LockModeType.PESSIMISTIC_READ);
    return entity;
  }
}
