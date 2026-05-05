package com.example.dogs.validation;

import com.example.dogs.dto.DogRequest;
import jakarta.inject.Singleton;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

@Singleton
public class ConsistentDogStateValidator implements ConstraintValidator<ConsistentDogState, DogRequest> {

    private static final Set<String> LEAVING_STATUSES = Set.of("LEFT", "RETIRED");

    @Override
    public boolean isValid(DogRequest req, ConstraintValidatorContext ctx) {
        if (req == null || req.statusCode() == null) {
            return true;
        }
        String status = req.statusCode().toUpperCase();
        boolean ok = true;
        ctx.disableDefaultConstraintViolation();

        if (LEAVING_STATUSES.contains(status)) {
            if (req.leavingDate() == null) {
                addViolation(ctx, "leavingDate", "is required when status is LEFT or RETIRED");
                ok = false;
            }
            if (req.leavingReasonCode() == null || req.leavingReasonCode().isBlank()) {
                addViolation(ctx, "leavingReasonCode", "is required when status is LEFT or RETIRED");
                ok = false;
            }
        } else {
            if (req.leavingDate() != null) {
                addViolation(ctx, "leavingDate", "must be null unless status is LEFT or RETIRED");
                ok = false;
            }
            if (req.leavingReasonCode() != null && !req.leavingReasonCode().isBlank()) {
                addViolation(ctx, "leavingReasonCode", "must be null unless status is LEFT or RETIRED");
                ok = false;
            }
        }

        if (req.birthDate() != null && req.dateAcquired() != null && req.birthDate().isAfter(req.dateAcquired())) {
            addViolation(ctx, "birthDate", "must be on or before dateAcquired");
            ok = false;
        }

        if (req.leavingDate() != null && req.dateAcquired() != null && req.leavingDate().isBefore(req.dateAcquired())) {
            addViolation(ctx, "leavingDate", "must be on or after dateAcquired");
            ok = false;
        }

        return ok;
    }

    private void addViolation(ConstraintValidatorContext ctx, String field, String message) {
        ctx.buildConstraintViolationWithTemplate(message)
            .addPropertyNode(field)
            .addConstraintViolation();
    }
}
