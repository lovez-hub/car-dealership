package org.example.domain.repository;

import org.example.domain.model.testdrive.TestDriveRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TestDriveRequestRepository {
    void save(TestDriveRequest request);

    Optional<TestDriveRequest> findById(UUID id);

    List<TestDriveRequest> findAll();
}
