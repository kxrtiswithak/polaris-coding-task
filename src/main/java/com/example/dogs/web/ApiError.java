package com.example.dogs.web;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;

@Serdeable
public record ApiError(String message, List<FieldError> errors) {

    @Serdeable
    public record FieldError(String field, String message) {}
}
