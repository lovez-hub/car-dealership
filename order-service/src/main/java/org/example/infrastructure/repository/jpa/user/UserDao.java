package org.example.infrastructure.repository.jpa.user;

import org.example.domain.model.user.Role;
import org.example.infrastructure.persistence.entity.user.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserDao extends JpaRepository<UserJpaEntity, UUID> {
    Optional<UserJpaEntity> findByIdAndRemovedFalse(UUID id);

    List<UserJpaEntity> findAllByRemovedFalse();

    List<UserJpaEntity> findByRoleAndRemovedFalse(Role role);
}
