package org.example.presentation.controllers.cars;

import java.math.BigDecimal;
import java.util.UUID;

public final class CarsQueryDto {

    private CarsQueryDto() {}

    public record CarResponse(
            UUID id,
            UUID modelId,
            String brand,
            String modelName,
            String color,
            String bodyType,
            String transmissionType,
            String driveType,
            int power,
            double volume,
            String fuelType,
            BigDecimal price,
            boolean available,
            boolean forTestDrive
    ) {}
}
