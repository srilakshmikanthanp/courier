package com.srilakshmikanthanp.courier.integration.outbox;

import com.srilakshmikanthanp.courier.inbox.Inbox;
import com.srilakshmikanthanp.courier.inbox.InboxRepository;
import com.srilakshmikanthanp.courier.outbox.Outbox;
import com.srilakshmikanthanp.courier.outbox.OutboxTransporter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class InboxOutboxTransporter implements OutboxTransporter {
  private final InboxRepository inboxRepository;
  private final long sourceId;

  private Inbox toInbox(Outbox message) {
    Inbox inbox = new Inbox();
    inbox.setSourceId(sourceId);
    inbox.setMessageId(message.getId());
    inbox.setEventType(message.getEventType());
    inbox.setPayload(message.getPayload());
    inbox.setCreatedAt(message.getCreatedAt());
    inbox.setReceivedAt(System.currentTimeMillis());
    return inbox;
  }

  @Override
  public void send(List<Outbox> messages) {
    inboxRepository.saveAll(messages.stream().map(this::toInbox).toList());
  }
}
