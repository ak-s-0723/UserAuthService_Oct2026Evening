package org.example.userauthserviceoct2026evening.repos;

import org.example.userauthserviceoct2026evening.models.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSessionRepo extends JpaRepository<UserSession,Long> {
    Optional<UserSession> findByToken(String token);
}
