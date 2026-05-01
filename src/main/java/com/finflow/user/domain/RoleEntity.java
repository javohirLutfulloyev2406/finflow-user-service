package com.finflow.user.domain;

import com.finflow.user.domain.base.AbstractAuditEntity;
import com.finflow.user.enums.RoleType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "roles", schema = "user_sch",
        uniqueConstraints = @UniqueConstraint(name = "uq_role_code", columnNames = "code"))
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RoleEntity extends AbstractAuditEntity<Long> implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "code", nullable = false, unique = true, updatable = false)
    private String code;

    @Column(name = "name_uz")
    private String nameUz;

    @Column(name = "name_en")
    private String nameEn;

    @Column(name = "name_ru")
    private String nameRu;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_type", nullable = false)
    private RoleType roleType;

    @Builder.Default
    @Column(name = "is_system_role", nullable = false)
    private boolean systemRole = false;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "roles_permissions", schema = "user_sch",
            joinColumns = @JoinColumn(name = "role_id", referencedColumnName = "id", foreignKey = @ForeignKey(name = "fk_roles_permissions_role_id")),
            inverseJoinColumns = @JoinColumn(name = "permission_id", referencedColumnName = "id", foreignKey = @ForeignKey(name = "fk_roles_permissions_permission_id")))
    @Builder.Default
    private Set<PermissionEntity> permissions = new LinkedHashSet<>();
}