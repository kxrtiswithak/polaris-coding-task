package com.example.dogs.service;

import com.example.dogs.domain.Supplier;
import com.example.dogs.repository.SupplierRepository;
import jakarta.inject.Singleton;
import jakarta.transaction.Transactional;

@Singleton
public class SupplierLookupService {

    private final SupplierRepository repository;

    public SupplierLookupService(SupplierRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Supplier getOrCreate(String name) {
        String trimmed = name.trim();
        return repository.findByNameIlike(trimmed).orElseGet(() -> {
            Supplier s = new Supplier();
            s.setName(trimmed);
            return repository.save(s);
        });
    }
}
