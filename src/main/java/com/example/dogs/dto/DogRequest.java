package com.example.dogs.dto;

import com.example.dogs.domain.Gender;
import com.example.dogs.validation.ConsistentDogState;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

@Serdeable
@Introspected
@ConsistentDogState
public record DogRequest(
    @NotBlank String name,
    @NotBlank String breed,
    @NotBlank String supplier,
    @NotBlank String badgeId,
    @NotNull Gender gender,
    @NotNull @PastOrPresent LocalDate birthDate,
    @NotNull @PastOrPresent LocalDate dateAcquired,
    @NotBlank String statusCode,
    LocalDate leavingDate,
    String leavingReasonCode,
    String kennellingCharacteristic
) {}
