package com.example.dogs.repository;

import com.example.dogs.domain.Dog;
import io.micronaut.data.annotation.Join;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.PageableRepository;

import java.util.Optional;
import java.util.UUID;

@JdbcRepository(dialect = Dialect.H2)
public interface DogRepository extends PageableRepository<Dog, UUID> {

    @Join(value = "supplier", type = Join.Type.FETCH)
    @Join(value = "status", type = Join.Type.FETCH)
    @Join(value = "leavingReason", type = Join.Type.LEFT_FETCH)
    Optional<Dog> findByIdAndDeletedAtIsNull(UUID id);

    @Join(value = "supplier", type = Join.Type.FETCH)
    @Join(value = "status", type = Join.Type.FETCH)
    @Join(value = "leavingReason", type = Join.Type.LEFT_FETCH)
    Page<Dog> findByDeletedAtIsNullAndNameIlikeAndBreedIlikeAndSupplierNameIlike(
        String name, String breed, String supplierName, Pageable pageable);
}
