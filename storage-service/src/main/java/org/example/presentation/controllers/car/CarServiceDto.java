package org.example.presentation.controllers.car;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.domain.model.car.*;

import java.math.BigDecimal;
import java.util.UUID;

public class CarServiceDto {

    public record CreateCarRequest(
            @NotNull UUID modelId,
            @NotNull Color color,
            @NotNull BodyType bodyType,
            @NotNull TransmissionType transmissionType,
            @NotNull DriveType driveType,
            @Positive int power,
            @Positive double volume,
            @NotNull FuelType fuelType,
            @NotNull @Positive BigDecimal price
    ) {
    }

    public record UpdatePriceRequest(
            @NotNull @Positive BigDecimal price
    ) {
    }

    public record UpdateColorRequest(
            @NotNull Color color
    ) {
    }

    public record UpdateEngineSpecRequest(
            @NotNull @Positive int power,
            @NotNull @Positive double volume,
            @NotNull FuelType fuelType
    ) {
    }

    public record CarResponse(UUID id, UUID modelId, String brand, String modelName, Color color, BodyType bodyType,
                              TransmissionType transmissionType, DriveType driveType, int power, double volume,
                              FuelType fuelType, BigDecimal price, boolean available, boolean forTestDrive) {
    }
}
