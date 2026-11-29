package com.certiverify.certificate.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import com.certiverify.certificate.model.IssuedCertificate;

public interface IssuedCertificateRepository
        extends JpaRepository<IssuedCertificate, Long> {

}