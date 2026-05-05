package com.example.dogs;

import io.micronaut.runtime.Micronaut;
import io.micronaut.serde.annotation.SerdeImport;

@SerdeImport(io.micronaut.data.model.Page.class)
public class Application {
    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
