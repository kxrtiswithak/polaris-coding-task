package com.example.dogs.dto;

import io.micronaut.data.model.Page;
import io.micronaut.serde.annotation.Serdeable;

import java.util.List;
import java.util.function.Function;

@Serdeable
public record PageResponse<T>(
    List<T> content,
    int pageNumber,
    int size,
    long totalSize,
    int totalPages
) {
    public static <S, T> PageResponse<T> from(Page<S> page, Function<S, T> mapper) {
        return new PageResponse<>(
            page.getContent().stream().map(mapper).toList(),
            page.getPageNumber(),
            page.getSize(),
            page.getTotalSize(),
            page.getTotalPages()
        );
    }
}
