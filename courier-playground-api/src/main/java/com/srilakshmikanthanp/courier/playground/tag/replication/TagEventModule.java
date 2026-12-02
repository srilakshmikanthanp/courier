package com.srilakshmikanthanp.courier.playground.tag.replication;

import com.srilakshmikanthanp.courier.event.EventHandlerRegistry;
import com.srilakshmikanthanp.courier.event.EventModule;
import com.srilakshmikanthanp.courier.event.EventRegistry;
import com.srilakshmikanthanp.courier.playground.tag.replication.event.TagDeleted;
import com.srilakshmikanthanp.courier.playground.tag.replication.event.TagUpserted;
import com.srilakshmikanthanp.courier.playground.tag.replication.handler.TagDeletedHandler;
import com.srilakshmikanthanp.courier.playground.tag.replication.handler.TagUpsertedHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TagEventModule implements EventModule {
  private final TagUpsertedHandler tagUpsertedHandler;
  private final TagDeletedHandler tagDeletedHandler;

  @Override
  public EventRegistry eventRegistry() {
    return EventRegistry.builder()
      .registerEvent("TagUpserted", TagUpserted.class)
      .registerEvent("TagDeleted", TagDeleted.class)
      .build();
  }

  @Override
  public EventHandlerRegistry eventHandlerRegistry() {
    return EventHandlerRegistry.builder()
      .registerEventHandler(TagUpserted.class, tagUpsertedHandler)
      .registerEventHandler(TagDeleted.class, tagDeletedHandler)
      .build();
  }
}
