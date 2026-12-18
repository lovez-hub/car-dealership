package org.example.application.service.car;

import org.example.domain.model.car.*;
import org.example.domain.model.valueobject.CarFilter;
import org.example.domain.model.valueobject.EngineSpec;
import org.example.domain.model.valueobject.Money;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.UUID;

public interface CarService {

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    Car createCar(UUID modelId, Color color, BodyType bodyType, TransmissionType transmissionType,
                  DriveType driveType, EngineSpec engineSpec, Money price);

    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    Car getCarById(UUID id);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    List<Car> getAllCars();

    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    List<Car> getAvailableCars();

    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    List<Car> getCarsByFilter(CarFilter filter);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    void updateCarPrice(UUID carId, Money newPrice);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    void updateCarColor(UUID carId, Color newColor);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    void updateCarEngineSpec(UUID carId, EngineSpec newSpec);

    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    void deleteCar(UUID id);

    Car getCarByIdInternal(UUID id);

    List<Car> getAvailableCarsInternal();
}
