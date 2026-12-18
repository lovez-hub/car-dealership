package org.example.domain.repository;

import org.example.domain.model.user.User;

import java.util.Optional;
import java.util.UUID;

public interface UserIdentityRepository {
    void save(UUID userId, String issuer, UUID sub);

    Optional<User> findUserByIssuerAndSub(String issuer, UUID sub);
}
