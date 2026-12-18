package org.example.presentation.controllers.order;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.application.service.configurator.ConfiguratorService;
import org.example.application.service.order.CustomOrderService;
import org.example.domain.model.configurator.CarConfiguration;
import org.example.domain.model.order.CustomOrderStatus;
import org.example.presentation.mapper.order.OrderApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/custom-orders")
@RequiredArgsConstructor
public class CustomOrderController {

    private final CustomOrderService customOrderService;
    private final ConfiguratorService configuratorService;
    private final OrderApiMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public CustomOrderServiceDto.CustomOrderResponse create(@Valid @RequestBody CustomOrderServiceDto.CreateCustomOrderRequest request) {
        CarConfiguration configuration = configuratorService.buildConfiguration(
                request.carModelId(),
                request.variantSelections()
        );
        return mapper.toResponse(customOrderService.createOrder(request.carModelId(), configuration));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN') or (hasRole('USER') and @securityService.isCustomOrderOwner(#id))")
    public CustomOrderServiceDto.CustomOrderResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(customOrderService.getOrderById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('ADMIN')")
    public List<CustomOrderServiceDto.CustomOrderResponse> getAll() {
        return customOrderService.getAllOrders().stream().map(mapper::toResponse).toList();
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN') or hasRole('WAREHOUSE_ADMIN')")
    public void changeStatus(@PathVariable UUID id, @Valid @RequestBody CustomOrderServiceDto.ChangeStatusRequest request) {
        customOrderService.changeOrderStatus(id, request.status());
    }

    @PatchMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @securityService.isCustomOrderOwner(#id))")
    public void cancelOrder(@PathVariable UUID id) {
        customOrderService.cancelOrder(id);
    }
}
