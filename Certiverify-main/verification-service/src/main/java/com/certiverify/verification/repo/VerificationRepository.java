
package com.certiverify.verification.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import com.certiverify.verification.model.Verification;

public interface VerificationRepository
        extends JpaRepository<Verification, Long> {
}
