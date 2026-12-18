package org.example.presentation.controllers.part;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.application.service.part.PartService;
import org.example.presentation.mapper.part.PartApiMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/parts")
@RequiredArgsConstructor
public class PartController {

    private final PartService partService;
    private final PartApiMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public PartServiceDto.PartResponse create(@Valid @RequestBody PartServiceDto.CreatePartRequest request) {
        return mapper.toResponse(partService.createPart(
                request.name(),
                request.description(),
                mapper.toMoney(request),
                request.quantity(),
                request.compatibleCarModelIds()
        ));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public PartServiceDto.PartResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(partService.getPartById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public List<PartServiceDto.PartResponse> getAll() {
        return partService.getAllParts().stream().map(mapper::toResponse).toList();
    }

    @PatchMapping("/{id}/name")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public void updateName(@PathVariable UUID id, @Valid @RequestBody PartServiceDto.UpdateNameRequest request) {
        partService.updatePartName(id, request.name());
    }

    @PatchMapping("/{id}/description")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public void updateDescription(@PathVariable UUID id, @Valid @RequestBody PartServiceDto.UpdateDescriptionRequest request) {
        partService.updatePartDescription(id, request.description());
    }

    @PatchMapping("/{id}/price")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public void updatePrice(@PathVariable UUID id, @Valid @RequestBody PartServiceDto.UpdatePriceRequest request) {
        partService.updatePartPrice(id, mapper.toMoney(request));
    }

    @PatchMapping("/{id}/quantity")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public void updateQuantity(@PathVariable UUID id, @Valid @RequestBody PartServiceDto.UpdateQuantityRequest request) {
        partService.updatePartQuantity(id, request.quantity());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('WAREHOUSE_ADMIN') or hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        partService.deletePart(id);
    }
}
