package com.srilakshmikanthanp.courier.integration.outbox;

import com.srilakshmikanthanp.courier.outbox.Outbox;
import com.srilakshmikanthanp.courier.outbox.OutboxTransportException;
import com.srilakshmikanthanp.courier.outbox.OutboxTransporter;

import java.util.List;

public class FailingOutboxTransporter implements OutboxTransporter {
  @Override
  public void send(List<Outbox> messages) {
    throw new OutboxTransportException("send failed");
  }
}
