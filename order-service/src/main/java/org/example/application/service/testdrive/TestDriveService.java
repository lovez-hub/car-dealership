package org.example.application.service.testdrive;

import org.example.domain.model.testdrive.TestDriveRequest;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface TestDriveService {

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    TestDriveRequest createRequest(UUID carId, OffsetDateTime dateTime);

    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    void addCarToTestDrive(UUID carId);

    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    void removeCarFromTestDrive(UUID carId);

    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    List<TestDriveRequest> getAllRequests();

    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    TestDriveRequest getRequestById(UUID id);
}
