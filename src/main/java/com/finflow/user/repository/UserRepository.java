package com.finflow.user.repository;

import com.finflow.user.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long>, JpaSpecificationExecutor<UserEntity> {

    Optional<UserEntity> findByUsername(String username);

    Optional<UserEntity> findByEmail(String email);

    @Query("SELECT u FROM UserEntity u WHERE u.username = :login OR u.email = :login")
    Optional<UserEntity> findByUsernameOrEmail(String login, String login2);

    @Query("""
                select distinct u from UserEntity u
                left join fetch u.roles r
                left join fetch r.permissions p
                where u.username = :username or u.email = :username
            """)
    Optional<UserEntity> findByUsernameWithRoles(@Param("username") String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    @Modifying
    @Query("UPDATE UserEntity u SET u.failedLoginAttempts = 0, u.lockedUntil = null WHERE u.id = :id")
    void resetLoginAttempts(Long id);
}