package org.example.infrastructure.persistence.entity.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.model.order.StockOrderStatus;
import org.example.infrastructure.persistence.entity.base.BaseJpaEntity;
import org.example.infrastructure.persistence.entity.user.UserJpaEntity;

import java.util.UUID;

@Entity
@Table(name = "stock_order")
@Getter
@Setter
@NoArgsConstructor
public class StockOrderJpaEntity extends BaseJpaEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private UserJpaEntity client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private UserJpaEntity manager;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Enumerated(EnumType.STRING)
    private StockOrderStatus status;
}
