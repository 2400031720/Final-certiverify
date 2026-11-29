
package com.certiverify.verification.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.certiverify.verification.model.Verification;
import com.certiverify.verification.repo.VerificationRepository;

@Service
public class VerificationService {

    private final VerificationRepository repository;

    public VerificationService(VerificationRepository repository) {
        this.repository = repository;
    }

    // CREATE
    public Verification create(Verification verification) {
        verification.setVerificationDate(Instant.now());
        return repository.save(verification);
    }

    // READ ALL
    public List<Verification> getAll() {
        return repository.findAll();
    }

    // READ BY ID
    public Verification getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Verification not found"));
    }

    // DELETE
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Verification not found");
        }

        repository.deleteById(id);
    }
}
