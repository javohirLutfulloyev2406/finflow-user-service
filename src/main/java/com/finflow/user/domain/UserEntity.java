package com.finflow.user.domain;

import com.finflow.user.domain.base.AbstractAuditEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;


import java.io.Serializable;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "users", schema = "user_sch",
        uniqueConstraints = {@UniqueConstraint(name = "uq_user_username",     columnNames = "username"),
                @UniqueConstraint(name = "uq_user_email",        columnNames = "email"),
                @UniqueConstraint(name = "uq_user_phone_number", columnNames = "phone_number")})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity extends AbstractAuditEntity<Long> implements UserDetails, Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "username", unique = true, updatable = false, nullable = false)
    private String username;

    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @Column(name = "phone_number", unique = true)
    private String phoneNumber;

    @Column(name = "password_hash", nullable = false)
    private String password;

    @Column(name = "pin_hash")
    private String pinHash;


    @Builder.Default
    @Column(name = "account_non_expired", nullable = false)
    private boolean accountNonExpired = true;


    @Builder.Default
    @Column(name = "account_non_locked", nullable = false)
    private boolean accountNonLocked = true;


    @Builder.Default
    @Column(name = "credentials_non_expired", nullable = false)
    private boolean credentialsNonExpired = true;


    @Builder.Default
    @Column(name = "enabled", nullable = false)
    private boolean enabled = false;


    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    @Column(name = "last_login_ip", length = 45) // IPv6 uchun 45 char
    private String lastLoginIp;


    @Builder.Default
    @Column(name = "failed_login_attempts", nullable = false)
    private int failedLoginAttempts = 0;

    @Column(name = "credentials_changed_at")
    private Instant credentialsChangedAt;


    @Column(name = "locked_until")
    private Instant lockedUntil;


    @Column(name = "telegram_chat_id")
    private String telegramChatId;

    @Builder.Default
    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    @Column(name = "deleted_at")
    private Instant deletedAt;



    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "users_roles", schema = "user_sch",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id", foreignKey = @ForeignKey(name = "fk_users_roles_user_id")),
            inverseJoinColumns = @JoinColumn(name = "role_id", referencedColumnName = "id", foreignKey = @ForeignKey(name = "fk_users_roles_role_id")))
    @Builder.Default
    private Set<RoleEntity> roles = new LinkedHashSet<>();


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .flatMap(role -> role.getPermissions().stream())
                .filter(PermissionEntity::isActive)
                .map(permission -> new SimpleGrantedAuthority(permission.getCode()))
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
    }

    @Override
    public boolean isAccountNonExpired() {
        return this.accountNonExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
        if (this.lockedUntil != null && Instant.now().isAfter(this.lockedUntil)) {
            return true;}
        return this.accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return this.credentialsNonExpired;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }
}