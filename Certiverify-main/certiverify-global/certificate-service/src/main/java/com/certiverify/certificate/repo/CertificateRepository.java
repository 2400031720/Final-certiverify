package com.certiverify.certificate.repo;
import com.certiverify.certificate.model.IssuedCertificate;import org.springframework.data.jpa.repository.JpaRepository;
public interface CertificateRepository extends JpaRepository<IssuedCertificate,Long>{}
