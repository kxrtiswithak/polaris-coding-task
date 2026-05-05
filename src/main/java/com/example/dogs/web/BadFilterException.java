package com.example.dogs.web;

public class BadFilterException extends RuntimeException {
    public BadFilterException(String message) {
        super(message);
    }
}
