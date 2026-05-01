package com.finflow.user.dto.specification;

import com.finflow.user.domain.RoleEntity;
import com.finflow.user.domain.UserEntity;
import com.finflow.user.dto.request.UserFilterRequest;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.Instant;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UserSpecification {

    public static Specification<UserEntity> filter(UserFilterRequest filter) {
        return Specification
                .where(hasSearch(filter.getSearch()))
                .and(isEnabled(filter.getEnabled()))
                .and(isLocked(filter.getLocked()))
                .and(hasRole(filter.getRole()));
    }

    private static Specification<UserEntity> hasSearch(String search) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(search)) return null;
            String pattern = "%" + search.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("username")), pattern),
                    cb.like(cb.lower(root.get("email")), pattern),
                    cb.like(cb.lower(root.get("fullName")), pattern)
            );
        };
    }

    private static Specification<UserEntity> isEnabled(Boolean enabled) {
        return (root, query, cb) ->
                enabled == null ? null : cb.equal(root.get("enabled"), enabled);
    }

    // lockedUntil > now => user hali ham locked
    private static Specification<UserEntity> isLocked(Boolean locked) {
        return (root, query, cb) -> {
            if (locked == null) return null;
            Predicate isLocked = cb.greaterThan(root.get("lockedUntil"), Instant.now());
            return locked ? isLocked : cb.or(cb.isNull(root.get("lockedUntil")), isLocked.not());
        };
    }

    private static Specification<UserEntity> hasRole(String roleCode) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(roleCode)) return null;
            Join<UserEntity, RoleEntity> roles = root.join("roles", JoinType.INNER);
            return cb.equal(roles.get("code"), roleCode);
        };
    }
}