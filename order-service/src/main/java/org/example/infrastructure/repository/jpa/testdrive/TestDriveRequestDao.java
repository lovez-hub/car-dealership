package org.example.infrastructure.repository.jpa.testdrive;

import org.example.infrastructure.persistence.entity.testdrive.TestDriveRequestJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TestDriveRequestDao extends JpaRepository<TestDriveRequestJpaEntity, UUID> {
    Optional<TestDriveRequestJpaEntity> findByIdAndRemovedFalse(UUID id);

    List<TestDriveRequestJpaEntity> findAllByRemovedFalse();
}
