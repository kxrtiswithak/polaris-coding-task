package com.example.dogs.repository;

import com.example.dogs.domain.LeavingReason;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;

import java.util.Optional;

@JdbcRepository(dialect = Dialect.H2)
public interface LeavingReasonRepository extends CrudRepository<LeavingReason, Short> {
    Optional<LeavingReason> findByCode(String code);
}
