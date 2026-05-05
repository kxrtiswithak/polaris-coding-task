package com.example.dogs.service;

import com.example.dogs.domain.Dog;
import com.example.dogs.domain.DogStatus;
import com.example.dogs.domain.LeavingReason;
import com.example.dogs.dto.DogRequest;
import com.example.dogs.repository.DogRepository;
import com.example.dogs.repository.DogStatusRepository;
import com.example.dogs.repository.LeavingReasonRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.UUID;

@Singleton
public class DogService {

    private final DogRepository dogRepository;
    private final DogStatusRepository statusRepository;
    private final LeavingReasonRepository leavingReasonRepository;
    private final SupplierLookupService supplierLookup;

    public DogService(DogRepository dogRepository,
                      DogStatusRepository statusRepository,
                      LeavingReasonRepository leavingReasonRepository,
                      SupplierLookupService supplierLookup) {
        this.dogRepository = dogRepository;
        this.statusRepository = statusRepository;
        this.leavingReasonRepository = leavingReasonRepository;
        this.supplierLookup = supplierLookup;
    }

    @Transactional
    public Dog create(DogRequest req) {
        Dog dog = new Dog();
        applyRequest(dog, req);
        return dogRepository.save(dog);
    }

    @Transactional
    public Dog replace(UUID id, DogRequest req) {
        Dog existing = dogRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new NotFoundException("Dog not found: " + id));
        applyRequest(existing, req);
        return dogRepository.update(existing);
    }

    @Transactional
    public Dog get(UUID id) {
        return dogRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new NotFoundException("Dog not found: " + id));
    }

    @Transactional
    public void softDelete(UUID id) {
        Dog dog = dogRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new NotFoundException("Dog not found: " + id));
        dog.setDeletedAt(Instant.now());
        dogRepository.update(dog);
    }

    @Transactional
    public Page<Dog> list(String name, String breed, String supplier, Pageable pageable) {
        return dogRepository.findByDeletedAtIsNullAndNameIlikeAndBreedIlikeAndSupplierNameIlike(
            wildcard(name), wildcard(breed), wildcard(supplier), pageable);
    }

    private static String wildcard(String s) {
        if (s == null || s.isBlank()) return "%";
        return "%" + s.trim() + "%";
    }

    private void applyRequest(Dog dog, DogRequest req) {
        dog.setName(req.name());
        dog.setBreed(req.breed());
        dog.setBadgeId(req.badgeId());
        dog.setGender(req.gender());
        dog.setBirthDate(req.birthDate());
        dog.setDateAcquired(req.dateAcquired());
        dog.setKennellingCharacteristic(req.kennellingCharacteristic());

        dog.setSupplier(supplierLookup.getOrCreate(req.supplier()));

        DogStatus status = statusRepository.findByCode(req.statusCode().toUpperCase())
            .orElseThrow(() -> new InvalidReferenceException("statusCode",
                "Unknown statusCode: " + req.statusCode()));
        dog.setStatus(status);

        if (req.leavingDate() != null) {
            dog.setLeavingDate(req.leavingDate());
        } else {
            dog.setLeavingDate(null);
        }

        if (req.leavingReasonCode() != null && !req.leavingReasonCode().isBlank()) {
            LeavingReason lr = leavingReasonRepository.findByCode(req.leavingReasonCode().toUpperCase())
                .orElseThrow(() -> new InvalidReferenceException("leavingReasonCode",
                    "Unknown leavingReasonCode: " + req.leavingReasonCode()));
            dog.setLeavingReason(lr);
        } else {
            dog.setLeavingReason(null);
        }
    }
}
