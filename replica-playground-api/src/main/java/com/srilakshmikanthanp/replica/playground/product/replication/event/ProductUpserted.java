package com.srilakshmikanthanp.replica.playground.product.replication.event;

import com.srilakshmikanthanp.replica.event.Event;
import com.srilakshmikanthanp.replica.playground.category.replication.event.CategoryUpserted;
import com.srilakshmikanthanp.replica.playground.product.Product;
import com.srilakshmikanthanp.replica.playground.tag.Tag;
import com.srilakshmikanthanp.replica.playground.tag.replication.event.TagUpserted;

import java.util.List;

/**
 * A product's full state, with its category and tags embedded, so a station can apply it without having them yet.
 */
public record ProductUpserted(String sku, CategoryUpserted category, String name, long price, List<TagUpserted> tags) implements Event {
  public ProductUpserted {
    tags = List.copyOf(tags);
  }

  public static ProductUpserted of(Product product) {
    return new ProductUpserted(
      product.getSku(),
      new CategoryUpserted(product.getCategory().getCode(), product.getCategory().getName()),
      product.getName(),
      product.getPrice(),
      product.getTags().stream().map(Tag::getName).sorted().map(TagUpserted::new).toList()
    );
  }
}
