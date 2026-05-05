package com.example.dogs.repository;

import com.example.dogs.domain.Supplier;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;

import java.util.Optional;
import java.util.UUID;

@JdbcRepository(dialect = Dialect.H2)
public interface SupplierRepository extends CrudRepository<Supplier, UUID> {
    Optional<Supplier> findByNameIlike(String name);
}
