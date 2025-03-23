package org.softuni.onlinegrocery.repository;

import java.util.Optional;

import org.softuni.onlinegrocery.domain.entities.Otp;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtpRepository extends JpaRepository<Otp, Long> {
    Optional<Otp> findByEmailAndOtpCode(String email, String otpCode);
}
