package org.example.infrastructure.persistence.entity.testdrive;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.infrastructure.persistence.entity.base.BaseJpaEntity;
import org.example.infrastructure.persistence.entity.user.UserJpaEntity;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "test_drive_request")
@Getter
@Setter
@NoArgsConstructor
public class TestDriveRequestJpaEntity extends BaseJpaEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private UserJpaEntity client;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Column(name = "date_time", nullable = false)
    private OffsetDateTime dateTime;
}
