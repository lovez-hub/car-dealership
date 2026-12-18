package org.example.presentation.controllers.car;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.application.service.car.CarService;
import org.example.domain.model.car.*;
import org.example.domain.model.valueobject.CarFilter;
import org.example.presentation.mapper.car.CarApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;
    private final CarApiMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public CarServiceDto.CarResponse create(@Valid @RequestBody CarServiceDto.CreateCarRequest request) {
        return mapper.toResponse(carService.createCar(
                request.modelId(),
                request.color(),
                request.bodyType(),
                request.transmissionType(),
                request.driveType(),
                mapper.toEngineSpec(request),
                mapper.toMoney(request)
        ));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public CarServiceDto.CarResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(carService.getCarById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public List<CarServiceDto.CarResponse> getAll() {
        return carService.getAllCars().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public List<CarServiceDto.CarResponse> getAvailable() {
        return carService.getAvailableCars().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/filter")
    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public List<CarServiceDto.CarResponse> getByFilter(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Color color,
            @RequestParam(required = false) BodyType bodyType,
            @RequestParam(required = false) TransmissionType transmissionType,
            @RequestParam(required = false) DriveType driveType,
            @RequestParam(required = false) FuelType fuelType,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer minPower,
            @RequestParam(required = false) Integer maxPower,
            @RequestParam(required = false) Double minVolume,
            @RequestParam(required = false) Double maxVolume
    ) {
        CarFilter filter = CarFilter.builder()
                .brand(brand)
                .model(model)
                .color(color)
                .bodyType(bodyType)
                .transmissionType(transmissionType)
                .driveType(driveType)
                .fuelType(fuelType)
                .minPrice(minPrice != null ? mapper.toMoney(minPrice) : null)
                .maxPrice(maxPrice != null ? mapper.toMoney(maxPrice) : null)
                .minPower(minPower)
                .maxPower(maxPower)
                .minVolume(minVolume)
                .maxVolume(maxVolume)
                .build();
        return carService.getCarsByFilter(filter).stream().map(mapper::toResponse).toList();
    }

    @PatchMapping("/{id}/price")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public void updatePrice(@PathVariable UUID id, @Valid @RequestBody CarServiceDto.UpdatePriceRequest request) {
        carService.updateCarPrice(id, mapper.toMoney(request));
    }

    @PatchMapping("/{id}/color")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public void updateColor(@PathVariable UUID id, @Valid @RequestBody CarServiceDto.UpdateColorRequest request) {
        carService.updateCarColor(id, request.color());
    }

    @PatchMapping("/{id}/engine")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public void updateEngine(@PathVariable UUID id, @Valid @RequestBody CarServiceDto.UpdateEngineSpecRequest request) {
        carService.updateCarEngineSpec(id, mapper.toEngineSpec(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        carService.deleteCar(id);
    }
}
