package org.example.application.service.car;

import lombok.RequiredArgsConstructor;
import org.example.domain.exceptions.EntityNotFoundException;
import org.example.domain.model.car.*;
import org.example.domain.model.valueobject.CarFilter;
import org.example.domain.model.valueobject.EngineSpec;
import org.example.domain.model.valueobject.Money;
import org.example.domain.repository.CarModelRepository;
import org.example.domain.repository.CarRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultCarService implements CarService {
    private final CarRepository carRepository;
    private final CarModelRepository carModelRepository;

    @Override
    public Car createCar(UUID modelId, Color color, BodyType bodyType, TransmissionType transmissionType,
                         DriveType driveType, EngineSpec engineSpec, Money price) {
        CarModel model = carModelRepository.findById(modelId)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found: " + modelId));
        Car car = new Car(UUID.randomUUID(), model, color, bodyType, transmissionType, driveType, engineSpec, price);
        carRepository.save(car);
        return car;
    }

    @Override
    public Car getCarById(UUID id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Car not found: " + id));
    }

    @Override
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    @Override
    public List<Car> getAvailableCars() {
        return carRepository.findAllAvailable();
    }

    @Override
    public List<Car> getCarsByFilter(CarFilter filter) {
        return carRepository.findByFilter(filter).stream()
                .filter(Car::isAvailable)
                .toList();
    }

    @Override
    public void updateCarPrice(UUID carId, Money newPrice) {
        Car car = getCarById(carId);
        car.updatePrice(newPrice);
        carRepository.save(car);
    }

    @Override
    public void updateCarColor(UUID carId, Color newColor) {
        Car car = getCarById(carId);
        car.updateColor(newColor);
        carRepository.save(car);
    }

    @Override
    public void updateCarEngineSpec(UUID carId, EngineSpec newSpec) {
        Car car = getCarById(carId);
        car.updateEngineSpec(newSpec);
        carRepository.save(car);
    }

    @Override
    public void deleteCar(UUID id) {
        getCarById(id);
        carRepository.deleteById(id);
    }

    @Override
    public Car getCarByIdInternal(UUID id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Car not found: " + id));
    }

    @Override
    public List<Car> getAvailableCarsInternal() {
        return carRepository.findAllAvailable();
    }
}
