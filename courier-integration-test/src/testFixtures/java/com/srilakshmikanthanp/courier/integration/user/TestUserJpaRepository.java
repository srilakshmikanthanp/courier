package com.srilakshmikanthanp.courier.integration.user;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface TestUserJpaRepository extends Repository<TestUser, Long> {
  List<TestUser> findAll();

  @Lock(LockModeType.PESSIMISTIC_READ)
  List<TestUser> findAllByIdGreaterThanOrderByIdAsc(long id, Limit limit);

  TestUser save(TestUser user);

  Optional<TestUser> findById(long id);

  long count();
}
