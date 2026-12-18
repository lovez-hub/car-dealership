package org.example.infrastructure.repository.jpa.configuration;

import org.example.infrastructure.persistence.entity.configurator.CarConfigurationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarConfigurationDao extends JpaRepository<CarConfigurationJpaEntity, UUID> {
    Optional<CarConfigurationJpaEntity> findByIdAndRemovedFalse(UUID id);

    List<CarConfigurationJpaEntity> findAllByRemovedFalse();
}
