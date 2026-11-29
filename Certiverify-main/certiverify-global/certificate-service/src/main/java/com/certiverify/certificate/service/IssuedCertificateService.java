
package com.certiverify.certificate.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.certiverify.certificate.model.IssuedCertificate;
import com.certiverify.certificate.repo.IssuedCertificateRepository;

@Service
public class IssuedCertificateService {

    private final IssuedCertificateRepository repository;

    public IssuedCertificateService(IssuedCertificateRepository repository) {
        this.repository = repository;
    }

    // CREATE
    public IssuedCertificate create(IssuedCertificate certificate) {
        return repository.save(certificate);
    }

    // READ ALL
    public List<IssuedCertificate> getAll() {
        return repository.findAll();
    }

    // READ BY ID
    public IssuedCertificate getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Certificate not found"));
    }

    // UPDATE
    public IssuedCertificate update(Long id, IssuedCertificate certificate) {

        IssuedCertificate existing = repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Certificate not found"));

        existing.setApplicationId(certificate.getApplicationId());
        existing.setUserId(certificate.getUserId());
        existing.setCourseName(certificate.getCourseName());
        existing.setIssueDate(certificate.getIssueDate());
        existing.setSignature(certificate.getSignature());

        return repository.save(existing);
    }

    // DELETE
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Certificate not found");
        }

        repository.deleteById(id);
    }
}
