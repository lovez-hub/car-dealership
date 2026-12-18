package org.example.domain.model.car;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exceptions.DomainValidationException;
import org.example.domain.model.valueobject.EngineSpec;
import org.example.domain.model.valueobject.Money;

import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class Car {
    @EqualsAndHashCode.Include
    private final UUID id;
    private final CarModel model;
    private Color color;
    private BodyType bodyType;
    private TransmissionType transmissionType;
    private DriveType driveType;
    private EngineSpec engineSpec;
    private Money price;
    private boolean available;
    private boolean forTestDrive;

    public Car(UUID id, CarModel model, Color color, BodyType bodyType,
               TransmissionType transmissionType, DriveType driveType,
               EngineSpec engineSpec, Money price) {
        if (model == null) throw new DomainValidationException("Model cannot be null");
        if (color == null) throw new DomainValidationException("Color cannot be null or blank");
        if (bodyType == null) throw new DomainValidationException("Body type cannot be null");
        if (transmissionType == null) throw new DomainValidationException("Transmission type cannot be null");
        if (driveType == null) throw new DomainValidationException("Drive type cannot be null");
        if (engineSpec == null) throw new DomainValidationException("Engine spec cannot be null");
        if (price == null) throw new DomainValidationException("Price cannot be null");
        this.id = id;
        this.model = model;
        this.color = color;
        this.bodyType = bodyType;
        this.transmissionType = transmissionType;
        this.driveType = driveType;
        this.engineSpec = engineSpec;
        this.price = price;
        this.available = true;
        this.forTestDrive = false;
    }

    public void markAsReserved() {
        this.available = false;
    }

    public void markAsAvailable() {
        this.available = true;
    }

    public void addToTestDrive() {
        this.forTestDrive = true;
    }

    public void removeFromTestDrive() {
        this.forTestDrive = false;
    }

    public void updatePrice(Money newPrice) {
        if (newPrice == null) throw new DomainValidationException("Price cannot be null");
        this.price = newPrice;
    }

    public void updateColor(Color newColor) {
        if (newColor == null)
            throw new DomainValidationException("Color cannot be null or blank");
        this.color = newColor;
    }

    public void updateEngineSpec(EngineSpec newSpec) {
        if (newSpec == null) throw new DomainValidationException("Engine spec cannot be null");
        this.engineSpec = newSpec;
    }
}