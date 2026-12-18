package org.example.domain.repository;

import org.example.domain.model.car.Car;
import org.example.domain.model.valueobject.CarFilter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarRepository {
    void save(Car car);

    Optional<Car> findById(UUID id);

    List<Car> findAll();

    List<Car> findAllAvailable();

    List<Car> findByFilter(CarFilter filter);

    void deleteById(UUID id);
}
