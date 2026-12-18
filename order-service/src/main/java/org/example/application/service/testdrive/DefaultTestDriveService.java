package org.example.application.service.testdrive;

import lombok.RequiredArgsConstructor;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.exceptions.UserIdentityNotSyncedException;
import org.example.domain.model.testdrive.TestDriveRequest;
import org.example.domain.model.user.User;
import org.example.domain.repository.TestDriveRequestRepository;
import org.example.application.service.security.CurrentUserProvider;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultTestDriveService implements TestDriveService {
    private final TestDriveRequestRepository testDriveRequestRepository;
    private final CurrentUserProvider securityService;

    @Override
    public TestDriveRequest createRequest(UUID carId, OffsetDateTime dateTime) {
        User client = securityService.getCurrentUser()
                .orElseThrow(() -> new UserIdentityNotSyncedException("Authenticated user is not registered in the system"));
        TestDriveRequest request = new TestDriveRequest(UUID.randomUUID(), client, carId, dateTime);
        testDriveRequestRepository.save(request);
        return request;
    }

    @Override
    public void addCarToTestDrive(UUID carId) {
    }

    @Override
    public void removeCarFromTestDrive(UUID carId) {
    }

    @Override
    public List<TestDriveRequest> getAllRequests() {
        return testDriveRequestRepository.findAll();
    }

    @Override
    public TestDriveRequest getRequestById(UUID id) {
        return testDriveRequestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Test drive request not found: " + id));
    }
}
