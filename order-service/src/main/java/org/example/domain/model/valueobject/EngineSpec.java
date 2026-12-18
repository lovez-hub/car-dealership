package org.example.domain.model.valueobject;

import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.car.FuelType;

public record EngineSpec(int power, double volume, FuelType fuelType) {
    public EngineSpec {
        if (fuelType == null) throw new DomainValidationException("Fuel type must not be null");
        if (power <= 0) throw new DomainValidationException("Power must be positive");
        if (fuelType != FuelType.ELECTRIC && volume <= 0) {
            throw new DomainValidationException("Volume must be positive for non-electric engines");
        }
    }
}
