package org.example.presentation.controllers.order;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.application.service.order.StockOrderService;
import org.example.domain.model.order.StockOrderStatus;
import org.example.presentation.mapper.order.OrderApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/stock-orders")
@RequiredArgsConstructor
public class StockOrderController {

    private final StockOrderService stockOrderService;
    private final OrderApiMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public StockOrderServiceDto.StockOrderResponse create(@Valid @RequestBody StockOrderServiceDto.CreateStockOrderRequest request) {
        return mapper.toResponse(stockOrderService.createOrder(request.carId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN') or (hasRole('USER') and @securityService.isStockOrderOwner(#id))")
    public StockOrderServiceDto.StockOrderResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(stockOrderService.getOrderById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('MANAGER') or hasRole('ADMIN')")
    public List<StockOrderServiceDto.StockOrderResponse> getAll() {
        return stockOrderService.getAllOrders().stream().map(mapper::toResponse).toList();
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN') or hasRole('WAREHOUSE_ADMIN')")
    public void changeStatus(@PathVariable UUID id, @Valid @RequestBody StockOrderServiceDto.ChangeStatusRequest request) {
        stockOrderService.changeOrderStatus(id, request.status());
    }

    @PatchMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @securityService.isStockOrderOwner(#id))")
    public void cancelOrder(@PathVariable UUID id) {
        stockOrderService.cancelOrder(id);
    }
}
