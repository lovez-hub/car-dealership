package org.example.infrastructure.repository.jpa.carmodel;

import org.example.infrastructure.persistence.entity.car.CarModelJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarModelDao extends JpaRepository<CarModelJpaEntity, UUID>, JpaSpecificationExecutor<CarModelJpaEntity> {
    Optional<CarModelJpaEntity> findByIdAndRemovedFalse(UUID id);

    List<CarModelJpaEntity> findAllByRemovedFalse();
}
