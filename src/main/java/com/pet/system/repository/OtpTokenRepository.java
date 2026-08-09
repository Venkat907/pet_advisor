package com.pet.system.repository;

import com.pet.system.model.OtpToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {
    Optional<OtpToken> findFirstByMobileNumberOrderByExpiryTimeDesc(String mobileNumber);
    Optional<OtpToken> findByMobileNumberAndOtpCode(String mobileNumber, String otpCode);
    void deleteByMobileNumber(String mobileNumber);
}
