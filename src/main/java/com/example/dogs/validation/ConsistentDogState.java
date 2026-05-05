package com.example.dogs.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ConsistentDogStateValidator.class)
public @interface ConsistentDogState {
    String message() default "Dog state is inconsistent";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
