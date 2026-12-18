package org.example.presentation.controllers.cars;

import lombok.RequiredArgsConstructor;
import org.example.infrastructure.grpc.StorageCarsGrpcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cars")
@RequiredArgsConstructor
public class CarsQueryController {

    private final StorageCarsGrpcClient storageClient;

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('ADMIN')")
    public List<CarsQueryDto.CarResponse> listAvailable() {
        return storageClient.listAvailableCars();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('ADMIN')")
    public CarsQueryDto.CarResponse getById(@PathVariable UUID id) {
        return storageClient.getCarById(id);
    }
}
