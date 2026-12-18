package org.example.infrastructure.repository.jpa.car;

import org.example.infrastructure.persistence.entity.car.CarJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarDao extends JpaRepository<CarJpaEntity, UUID>, JpaSpecificationExecutor<CarJpaEntity> {
    Optional<CarJpaEntity> findByIdAndRemovedFalse(UUID id);

    List<CarJpaEntity> findAllByRemovedFalse();

    List<CarJpaEntity> findAllByAvailableTrueAndRemovedFalse();
}
