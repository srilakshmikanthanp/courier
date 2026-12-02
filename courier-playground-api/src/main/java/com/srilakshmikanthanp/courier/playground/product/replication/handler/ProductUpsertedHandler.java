package com.srilakshmikanthanp.courier.playground.product.replication.handler;

import com.srilakshmikanthanp.courier.event.EventHandler;
import com.srilakshmikanthanp.courier.playground.category.CategoryRepository;
import com.srilakshmikanthanp.courier.playground.category.replication.handler.CategoryUpsertedHandler;
import com.srilakshmikanthanp.courier.playground.product.Product;
import com.srilakshmikanthanp.courier.playground.product.ProductRepository;
import com.srilakshmikanthanp.courier.playground.product.replication.event.ProductUpserted;
import com.srilakshmikanthanp.courier.playground.tag.TagRepository;
import com.srilakshmikanthanp.courier.playground.tag.replication.event.TagUpserted;
import com.srilakshmikanthanp.courier.playground.tag.replication.handler.TagUpsertedHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class ProductUpsertedHandler implements EventHandler<ProductUpserted> {
  private final ProductRepository products;
  private final CategoryRepository categories;
  private final TagRepository tags;
  private final CategoryUpsertedHandler categoryUpsertedHandler;
  private final TagUpsertedHandler tagUpsertedHandler;

  @Override
  public void handle(ProductUpserted event) {
    categoryUpsertedHandler.handle(event.category());
    event.tags().forEach(tagUpsertedHandler::handle);

    Product product = products.findById(event.sku()).orElseGet(Product::new);
    product.setSku(event.sku());
    product.setCategory(categories.getReferenceById(event.category().code()));
    product.setName(event.name());
    product.setPrice(event.price());
    product.setTags(new HashSet<>(event.tags().stream().map(TagUpserted::name).map(tags::getReferenceById).toList()));
    products.save(product);
  }
}
