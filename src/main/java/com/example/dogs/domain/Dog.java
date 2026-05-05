package com.example.dogs.domain;

import io.micronaut.data.annotation.AutoPopulated;
import io.micronaut.data.annotation.DateCreated;
import io.micronaut.data.annotation.DateUpdated;
import io.micronaut.data.annotation.Id;
import io.micronaut.data.annotation.MappedEntity;
import io.micronaut.data.annotation.MappedProperty;
import io.micronaut.data.annotation.Relation;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@MappedEntity("dog")
public class Dog {

    @Id
    @AutoPopulated
    private UUID id;

    private String name;
    private String breed;

    @Relation(Relation.Kind.MANY_TO_ONE)
    @MappedProperty("supplier_id")
    private Supplier supplier;

    @MappedProperty("badge_id")
    private String badgeId;

    private Gender gender;

    @MappedProperty("birth_date")
    private LocalDate birthDate;

    @MappedProperty("date_acquired")
    private LocalDate dateAcquired;

    @Relation(Relation.Kind.MANY_TO_ONE)
    @MappedProperty("status_id")
    private DogStatus status;

    @MappedProperty("leaving_date")
    private LocalDate leavingDate;

    @Relation(value = Relation.Kind.MANY_TO_ONE)
    @MappedProperty("leaving_reason_id")
    private LeavingReason leavingReason;

    @MappedProperty("kennelling_characteristic")
    private String kennellingCharacteristic;

    @MappedProperty("deleted_at")
    private Instant deletedAt;

    @DateCreated
    private Instant createdAt;

    @DateUpdated
    private Instant updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }
    public String getBadgeId() { return badgeId; }
    public void setBadgeId(String badgeId) { this.badgeId = badgeId; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public LocalDate getDateAcquired() { return dateAcquired; }
    public void setDateAcquired(LocalDate dateAcquired) { this.dateAcquired = dateAcquired; }
    public DogStatus getStatus() { return status; }
    public void setStatus(DogStatus status) { this.status = status; }
    public LocalDate getLeavingDate() { return leavingDate; }
    public void setLeavingDate(LocalDate leavingDate) { this.leavingDate = leavingDate; }
    public LeavingReason getLeavingReason() { return leavingReason; }
    public void setLeavingReason(LeavingReason leavingReason) { this.leavingReason = leavingReason; }
    public String getKennellingCharacteristic() { return kennellingCharacteristic; }
    public void setKennellingCharacteristic(String kennellingCharacteristic) { this.kennellingCharacteristic = kennellingCharacteristic; }
    public Instant getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
