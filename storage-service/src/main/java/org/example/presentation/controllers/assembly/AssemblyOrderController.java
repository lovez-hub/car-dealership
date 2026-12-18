package org.example.presentation.controllers.assembly;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.application.service.assembly.AssemblyOrderService;
import org.example.presentation.mapper.assembly.AssemblyOrderApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assembly-orders")
@RequiredArgsConstructor
public class AssemblyOrderController {

    private final AssemblyOrderService service;
    private final AssemblyOrderApiMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public AssemblyOrderServiceDto.AssemblyOrderResponse create(
            @Valid @RequestBody AssemblyOrderServiceDto.CreateRequest request) {
        return mapper.toResponse(service.create(
                request.sourceOrderId(),
                request.orderType(),
                request.carId(),
                request.carModelId(),
                request.requiredPartIds()
        ));
    }

    @GetMapping
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public List<AssemblyOrderServiceDto.AssemblyOrderResponse> getAll() {
        return service.getAll().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public AssemblyOrderServiceDto.AssemblyOrderResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(service.getById(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public AssemblyOrderServiceDto.AssemblyOrderResponse updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody AssemblyOrderServiceDto.UpdateStatusRequest request) {
        return mapper.toResponse(service.updateStatus(id, request.status()));
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public AssemblyOrderServiceDto.AssemblyOrderResponse assign(
            @PathVariable UUID id,
            @Valid @RequestBody AssemblyOrderServiceDto.AssignRequest request) {
        return mapper.toResponse(service.assignTo(id, request.assigneeId()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
