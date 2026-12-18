package org.example.infrastructure.persistence.entity.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.model.order.CustomOrderStatus;
import org.example.infrastructure.persistence.entity.base.BaseJpaEntity;
import org.example.infrastructure.persistence.entity.car.CarModelJpaEntity;
import org.example.infrastructure.persistence.entity.configurator.CarConfigurationJpaEntity;
import org.example.infrastructure.persistence.entity.user.UserJpaEntity;

@Entity
@Table(name = "custom_order")
@Getter
@Setter
@NoArgsConstructor
public class CustomOrderJpaEntity extends BaseJpaEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private UserJpaEntity client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private UserJpaEntity manager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_model_id")
    private CarModelJpaEntity carModel;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "configuration_id")
    private CarConfigurationJpaEntity configuration;

    @Enumerated(EnumType.STRING)
    private CustomOrderStatus status;
}
