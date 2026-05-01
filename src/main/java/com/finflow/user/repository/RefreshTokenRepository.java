package com.finflow.user.repository;

import com.finflow.user.domain.RefreshTokenEntity;
import com.finflow.user.domain.UserEntity;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {
    Optional<RefreshTokenEntity> findByToken(@NotBlank String refreshToken);

    void deleteAllByUser(UserEntity user);
}
