package com.srilakshmikanthanp.courier.playground.category.replication;

import com.srilakshmikanthanp.courier.event.EventHandlerRegistry;
import com.srilakshmikanthanp.courier.event.EventModule;
import com.srilakshmikanthanp.courier.event.EventRegistry;
import com.srilakshmikanthanp.courier.playground.category.replication.event.CategoryDeleted;
import com.srilakshmikanthanp.courier.playground.category.replication.event.CategoryUpserted;
import com.srilakshmikanthanp.courier.playground.category.replication.handler.CategoryDeletedHandler;
import com.srilakshmikanthanp.courier.playground.category.replication.handler.CategoryUpsertedHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryEventModule implements EventModule {
  private final CategoryUpsertedHandler categoryUpsertedHandler;
  private final CategoryDeletedHandler categoryDeletedHandler;

  @Override
  public EventRegistry eventRegistry() {
    return EventRegistry.builder()
      .registerEvent("CategoryUpserted", CategoryUpserted.class)
      .registerEvent("CategoryDeleted", CategoryDeleted.class)
      .build();
  }

  @Override
  public EventHandlerRegistry eventHandlerRegistry() {
    return EventHandlerRegistry.builder()
      .registerEventHandler(CategoryUpserted.class, categoryUpsertedHandler)
      .registerEventHandler(CategoryDeleted.class, categoryDeletedHandler)
      .build();
  }
}
