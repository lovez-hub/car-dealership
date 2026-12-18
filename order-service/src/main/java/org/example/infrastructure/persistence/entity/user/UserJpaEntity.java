package org.example.infrastructure.persistence.entity.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.model.user.Role;
import org.example.infrastructure.persistence.entity.base.BaseJpaEntity;
import org.example.infrastructure.persistence.entity.embeddable.EmailEmbeddable;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class UserJpaEntity extends BaseJpaEntity {
    private String name;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "value", column = @jakarta.persistence.Column(name = "value"))
    })
    private EmailEmbeddable email;

    @Enumerated(EnumType.STRING)
    private Role role;
}
