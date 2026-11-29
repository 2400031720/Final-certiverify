package com.certiverify.application.repo;
import com.certiverify.application.model.CertificateApplication;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ApplicationRepository extends JpaRepository<CertificateApplication,Long> {}
