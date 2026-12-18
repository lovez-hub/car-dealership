package org.example.domain.model.valueobject;

import lombok.Builder;
import lombok.Getter;
import org.example.domain.model.car.*;

@Getter
@Builder
public class CarFilter {
    private final Money minPrice;
    private final Money maxPrice;
    private final String brand;
    private final String model;
    private final BodyType bodyType;
    private final FuelType fuelType;
    private final Integer minPower;
    private final Integer maxPower;
    private final Double minVolume;
    private final Double maxVolume;
    private final TransmissionType transmissionType;
    private final DriveType driveType;
    private final Color color;
}
