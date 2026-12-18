package org.example.presentation.controllers.testdrive;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

public class TestDriveServiceDto {

    public record CreateTestDriveRequest(
            @NotNull UUID carId,
            @NotNull @Future OffsetDateTime dateTime
    ) {
    }

    public record TestDriveResponse(
            UUID id,
            UUID clientId,
            String clientName,
            UUID carId,
            OffsetDateTime dateTime
    ) {
    }
}
