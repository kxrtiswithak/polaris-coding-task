package com.example.dogs.web;

import com.example.dogs.service.InvalidReferenceException;
import com.example.dogs.service.NotFoundException;
import io.micronaut.context.annotation.Requires;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import jakarta.inject.Singleton;

import java.util.List;

public class GlobalExceptionHandler {

    @Produces
    @Singleton
    @Requires(classes = {NotFoundException.class, ExceptionHandler.class})
    public static class NotFoundHandler implements ExceptionHandler<NotFoundException, HttpResponse<ApiError>> {
        @Override public HttpResponse<ApiError> handle(HttpRequest request, NotFoundException e) {
            return HttpResponse.notFound(new ApiError(e.getMessage(), List.of()));
        }
    }

    @Produces
    @Singleton
    @Requires(classes = {InvalidReferenceException.class, ExceptionHandler.class})
    public static class InvalidReferenceHandler implements ExceptionHandler<InvalidReferenceException, HttpResponse<ApiError>> {
        @Override public HttpResponse<ApiError> handle(HttpRequest request, InvalidReferenceException e) {
            return HttpResponse.badRequest(new ApiError(e.getMessage(),
                List.of(new ApiError.FieldError(e.getField(), e.getMessage()))));
        }
    }

    @Produces
    @Singleton
    @Requires(classes = {BadFilterException.class, ExceptionHandler.class})
    public static class BadFilterHandler implements ExceptionHandler<BadFilterException, HttpResponse<ApiError>> {
        @Override public HttpResponse<ApiError> handle(HttpRequest request, BadFilterException e) {
            return HttpResponse.badRequest(new ApiError(e.getMessage(),
                List.of(new ApiError.FieldError("filter", e.getMessage()))));
        }
    }

}
