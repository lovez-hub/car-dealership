package org.example.presentation.controllers.testdrive;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.application.service.testdrive.TestDriveService;
import org.example.presentation.mapper.testdrive.TestDriveApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/test-drives")
@RequiredArgsConstructor
public class TestDriveController {

    private final TestDriveService testDriveService;
    private final TestDriveApiMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public TestDriveServiceDto.TestDriveResponse create(@Valid @RequestBody TestDriveServiceDto.CreateTestDriveRequest request) {
        return mapper.toResponse(testDriveService.createRequest(request.carId(), request.dateTime()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public TestDriveServiceDto.TestDriveResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(testDriveService.getRequestById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public List<TestDriveServiceDto.TestDriveResponse> getAll() {
        return testDriveService.getAllRequests().stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/cars/{carId}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public void addCarToTestDrive(@PathVariable UUID carId) {
        testDriveService.addCarToTestDrive(carId);
    }

    @DeleteMapping("/cars/{carId}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public void removeCarFromTestDrive(@PathVariable UUID carId) {
        testDriveService.removeCarFromTestDrive(carId);
    }
}
