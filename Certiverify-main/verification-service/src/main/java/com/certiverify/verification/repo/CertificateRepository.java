package com.certiverify.verification.repo;import com.certiverify.verification.model.IssuedCertificate;import org.springframework.data.jpa.repository.JpaRepository;
public interface CertificateRepository extends JpaRepository<IssuedCertificate,Long>{}
