package org.example.presentation.controllers.carmodel;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.application.service.carmodel.CarModelService;
import org.example.domain.model.configurator.NodeType;
import org.example.presentation.mapper.car.CarApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/car-models")
@RequiredArgsConstructor
public class CarModelController {

    private final CarModelService carModelService;
    private final CarApiMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public CarModelServiceDto.CarModelResponse create(@Valid @RequestBody CarModelServiceDto.CreateCarModelRequest request) {
        return mapper.toResponse(carModelService.createCarModel(
                request.brand(), request.name(), request.price(), request.requiredNodes()
        ));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public CarModelServiceDto.CarModelResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(carModelService.getCarModelById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public List<CarModelServiceDto.CarModelResponse> getAll(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Set<NodeType> nodeTypes
    ) {
        if (brand != null || (nodeTypes != null && !nodeTypes.isEmpty())) {
            return carModelService.getCarModelsByFilter(brand, nodeTypes)
                    .stream().map(mapper::toResponse).toList();
        }
        return carModelService.getAllCarModels().stream().map(mapper::toResponse).toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        carModelService.deleteCarModel(id);
    }
}
