package org.example.infrastructure.persistence.entity.car;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.model.car.BodyType;
import org.example.domain.model.car.Color;
import org.example.domain.model.car.DriveType;
import org.example.domain.model.car.TransmissionType;
import org.example.infrastructure.persistence.entity.base.BaseJpaEntity;
import org.example.infrastructure.persistence.entity.embeddable.EngineSpecEmbeddable;
import org.example.infrastructure.persistence.entity.embeddable.MoneyEmbeddable;

@Entity
@Table(name = "car")
@Getter
@Setter
@NoArgsConstructor
public class CarJpaEntity extends BaseJpaEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_model_id")
    private CarModelJpaEntity model;

    @Enumerated(EnumType.STRING)
    private Color color;

    @Enumerated(EnumType.STRING)
    private BodyType bodyType;

    @Enumerated(EnumType.STRING)
    private TransmissionType transmissionType;

    @Enumerated(EnumType.STRING)
    private DriveType driveType;

    @Embedded
    private EngineSpecEmbeddable engineSpec;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "value", column = @Column(name = "value"))
    })
    private MoneyEmbeddable price;

    private boolean available;

    private boolean forTestDrive;
}
