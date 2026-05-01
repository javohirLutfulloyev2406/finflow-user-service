package com.finflow.user.repository;

import com.finflow.user.domain.RoleEntity;
import com.finflow.user.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long> {
    Optional<RoleEntity> findByCode(String code);

    boolean existsByCode(String code);

    List<RoleEntity> findAllByRoleType(RoleType roleType);
}