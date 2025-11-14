package ar.uba.fi.ingsoft1.buffet.user.verification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Long> {
    Optional<VerificationCode> findTopByEmailOrderByExpiresAtDesc(String email);

    Optional<VerificationCode> findByEmailAndCode(String email, String code);
}
