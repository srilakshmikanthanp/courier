package com.srilakshmikanthanp.replica.playground.product.replication;

import com.srilakshmikanthanp.replica.outbox.backfill.BackfillJob;
import com.srilakshmikanthanp.replica.outbox.backfill.EventBatch;
import com.srilakshmikanthanp.replica.outbox.backfill.EventSource;
import com.srilakshmikanthanp.replica.playground.product.Product;
import com.srilakshmikanthanp.replica.playground.product.ProductRepository;
import com.srilakshmikanthanp.replica.playground.product.replication.event.ProductUpserted;
import com.srilakshmikanthanp.replica.playground.replication.Master;
import com.srilakshmikanthanp.replica.playground.replication.backfill.KeyCursor;
import com.srilakshmikanthanp.replica.playground.replication.database.lock.ShareLock;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Master
@Component
@RequiredArgsConstructor
public class ProductEventSource implements EventSource<ProductUpserted, KeyCursor> {
  private final ProductRepository products;
  private final ShareLock shareLock;

  @Override
  public EventBatch<ProductUpserted, KeyCursor> getNextBatch(BackfillJob job, KeyCursor cursor, int limit) {
    String after = cursor == null ? null : cursor.last();
    List<Product> rows = after == null ? products.firstPage(PageRequest.of(0, limit)) : products.pageAfter(after, PageRequest.of(0, limit));
    Set<Object> embedded = new LinkedHashSet<>();

    for (Product row : rows) {
      embedded.add(row.getCategory());
      embedded.addAll(row.getTags());
    }

    embedded.forEach(shareLock::lock);
    List<ProductUpserted> events = rows.stream().map(ProductUpserted::of).toList();
    String last = rows.isEmpty() ? after : rows.getLast().getSku();
    return new EventBatch<>(events, new KeyCursor(last), rows.size() == limit);
  }

  @Override
  public Class<KeyCursor> getCursorClass() {
    return KeyCursor.class;
  }
}
