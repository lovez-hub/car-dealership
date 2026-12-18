package org.example.infrastructure.persistence.mapper;

import org.example.domain.model.valueobject.Email;
import org.example.domain.model.valueobject.EngineSpec;
import org.example.domain.model.valueobject.Money;
import org.example.infrastructure.persistence.entity.embeddable.EmailEmbeddable;
import org.example.infrastructure.persistence.entity.embeddable.EngineSpecEmbeddable;
import org.example.infrastructure.persistence.entity.embeddable.MoneyEmbeddable;
import org.springframework.stereotype.Component;

@Component
public class EmbeddableMapper {

    public EmailEmbeddable toEmbeddable(Email email) {
        EmailEmbeddable embeddable = new EmailEmbeddable();
        embeddable.setValue(email.value());
        return embeddable;
    }

    public MoneyEmbeddable toEmbeddable(Money money) {
        MoneyEmbeddable embeddable = new MoneyEmbeddable();
        embeddable.setValue(money.value());
        return embeddable;
    }

    public EngineSpecEmbeddable toEmbeddable(EngineSpec engineSpec) {
        EngineSpecEmbeddable embeddable = new EngineSpecEmbeddable();
        embeddable.setPower(engineSpec.power());
        embeddable.setVolume(engineSpec.volume());
        embeddable.setFuelType(engineSpec.fuelType());
        return embeddable;
    }

    public Money toDomain(MoneyEmbeddable embeddable) {
        return new Money(embeddable.getValue());
    }

    public EngineSpec toDomain(EngineSpecEmbeddable embeddable) {
        return new EngineSpec(embeddable.getPower(), embeddable.getVolume(), embeddable.getFuelType());
    }
}
