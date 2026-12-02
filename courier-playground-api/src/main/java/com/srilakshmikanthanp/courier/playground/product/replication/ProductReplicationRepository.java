package com.srilakshmikanthanp.courier.playground.product.replication;

import com.srilakshmikanthanp.courier.playground.category.CategoryRepository;
import com.srilakshmikanthanp.courier.playground.product.Product;
import com.srilakshmikanthanp.courier.playground.product.ProductRepository;
import com.srilakshmikanthanp.courier.playground.product.replication.event.ProductDeleted;
import com.srilakshmikanthanp.courier.playground.product.replication.event.ProductUpserted;
import com.srilakshmikanthanp.courier.playground.replication.Master;
import com.srilakshmikanthanp.courier.playground.replication.database.lock.ShareLock;
import com.srilakshmikanthanp.courier.playground.replication.outbox.ReplicationWriter;
import com.srilakshmikanthanp.courier.playground.tag.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.NoSuchElementException;
import java.util.function.Supplier;

@Master
@Repository
@RequiredArgsConstructor
public class ProductReplicationRepository {
  private final ProductRepository products;
  private final CategoryRepository categories;
  private final TagRepository tags;
  private final ShareLock shareLock;
  private final ReplicationWriter replicationWriter;

  private Product applyChange(Supplier<Product> change) {
    return replicationWriter.write(() -> {
      Product saved = products.saveAndFlush(change.get());
      shareLock.lock(saved.getCategory());
      saved.getTags().forEach(shareLock::lock);
      return saved;
    }, ProductUpserted::of);
  }

  public Product save(Product input) {
    return applyChange(() -> {
      Product product = products.findById(input.getSku()).orElseGet(Product::new);
      product.setSku(input.getSku());
      product.setCategory(categories.findById(input.getCategory().getCode()).orElseThrow(() -> new NoSuchElementException("No category " + input.getCategory().getCode())));
      product.setName(input.getName());
      product.setPrice(input.getPrice());
      return product;
    });
  }

  public void addTag(String sku, String tagName) {
    applyChange(() -> {
      Product product = products.findById(sku).orElseThrow(() -> new NoSuchElementException("No product " + sku));
      product.getTags().add(tags.findById(tagName).orElseThrow(() -> new NoSuchElementException("No tag " + tagName)));
      return product;
    });
  }

  public void removeTag(String sku, String tagName) {
    applyChange(() -> {
      Product product = products.findById(sku).orElseThrow(() -> new NoSuchElementException("No product " + sku));
      product.getTags().removeIf(tag -> tag.getName().equals(tagName));
      return product;
    });
  }

  public void delete(String sku) {
    replicationWriter.write(() -> {
      products.deleteById(sku);
      products.flush();
      return sku;
    }, ProductDeleted::new);
  }
}
