package org.example.infrastructure.persistence.entity.user;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "user_identity",
        uniqueConstraints = @UniqueConstraint(columnNames = {"issuer", "sub"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserIdentityJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserJpaEntity user;

    @Column(nullable = false)
    private String issuer;

    @Column(nullable = false)
    private UUID sub;
}
