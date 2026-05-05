package com.example.dogs.dto;

import com.example.dogs.domain.Gender;
import io.micronaut.serde.annotation.Serdeable;

import java.time.LocalDate;
import java.util.UUID;

@Serdeable
public record DogResponse(
    UUID id,
    String name,
    String breed,
    String supplier,
    String badgeId,
    Gender gender,
    LocalDate birthDate,
    LocalDate dateAcquired,
    String statusCode,
    LocalDate leavingDate,
    String leavingReasonCode,
    String kennellingCharacteristic
) {}
