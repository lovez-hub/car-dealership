package org.example.presentation.mapper.part;

import org.example.domain.model.part.Part;
import org.example.domain.model.valueobject.Money;
import org.example.presentation.controllers.part.PartServiceDto;
import org.springframework.stereotype.Component;

@Component
public class PartApiMapper {

    public PartServiceDto.PartResponse toResponse(Part part) {
        return new PartServiceDto.PartResponse(
                part.getId(),
                part.getName(),
                part.getDescription(),
                part.getPrice() != null ? part.getPrice().value() : null,
                part.getQuantity(),
                part.getCompatibleCarModelIds()
        );
    }

    public Money toMoney(PartServiceDto.CreatePartRequest request) {
        return new Money(request.price());
    }

    public Money toMoney(PartServiceDto.UpdatePriceRequest request) {
        return new Money(request.price());
    }
}
