package com.srilakshmikanthanp.courier.playground.replication.outbox;

import com.srilakshmikanthanp.courier.event.Event;
import com.srilakshmikanthanp.courier.outbox.OutboxTransactionExecutor;
import com.srilakshmikanthanp.courier.outbox.TransactionalOperationResult;
import com.srilakshmikanthanp.courier.playground.replication.Master;
import com.srilakshmikanthanp.courier.station.Station;
import com.srilakshmikanthanp.courier.station.StationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;


@Master
@Component
@RequiredArgsConstructor
public class ReplicationWriter {
  private final OutboxTransactionExecutor outboxTransactionExecutor;
  private final StationRepository stationRepository;

  public <R, E extends Event> R write(Supplier<R> writer, Function<R, E> eventFor) {
    return outboxTransactionExecutor.execute(() -> {
      List<Long> stationIds = stationRepository.findAll().stream().map(Station::getId).toList();
      R result = writer.get();
      return TransactionalOperationResult.broadcast(result, eventFor.apply(result), stationIds);
    }).result();
  }
}
