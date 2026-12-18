package org.example.infrastructure.repository.jpa.user;

import org.example.infrastructure.persistence.entity.user.UserIdentityJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserIdentityDao extends JpaRepository<UserIdentityJpaEntity, UUID> {
    Optional<UserIdentityJpaEntity> findByIssuerAndSub(String issuer, UUID sub);
}
