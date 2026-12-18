package org.example.infrastructure.persistence.entity.embeddable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.model.car.FuelType;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class EngineSpecEmbeddable {
    @Column(name = "power")
    private int power;

    @Column(name = "volume")
    private double volume;

    @Enumerated(EnumType.STRING)
    @Column(name = "fuel_type")
    private FuelType fuelType;
}
