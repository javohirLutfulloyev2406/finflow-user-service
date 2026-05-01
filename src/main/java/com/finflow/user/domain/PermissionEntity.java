package com.finflow.user.domain;

import com.finflow.user.config.listener.HistoryListener;
import com.finflow.user.domain.base.AbstractAuditEntity;
import com.finflow.user.enums.PermissionAction;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.security.core.GrantedAuthority;
import java.io.Serializable;

@Entity
@Table(name = "permissions", schema = "user_sch",
        uniqueConstraints = @UniqueConstraint(name = "uq_permission_code", columnNames = "code"))
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(HistoryListener.class)
public class PermissionEntity extends AbstractAuditEntity<Long> implements Serializable, GrantedAuthority {

    private static final long serialVersionUID = 1L;

    @Column(name = "code", nullable = false, unique = true, updatable = false)
    private String code;

    @Column(name = "resource", nullable = false)
    private String resource;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false)
    private PermissionAction action;

    @Column(name = "description")
    private String description;


    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Override
    public String getAuthority() {
        return this.code;
    }
}