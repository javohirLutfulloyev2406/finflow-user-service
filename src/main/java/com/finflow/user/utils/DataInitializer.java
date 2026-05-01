package com.finflow.user.utils;

import com.finflow.user.domain.PermissionEntity;
import com.finflow.user.domain.RoleEntity;
import com.finflow.user.enums.PermissionAction;
import com.finflow.user.enums.RoleType;
import com.finflow.user.repository.PermissionRepository;
import com.finflow.user.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static com.finflow.user.enums.PermissionCodes.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("Seeding roles and permissions...");
        seedPermissions();
        seedRoles();
        log.info("Seeding completed.");
    }

    private void seedPermissions() {
        List<Object[]> perms = List.of(
                new Object[]{USER_CREATE, "USER", PermissionAction.CREATE},
                new Object[]{USER_READ,   "USER", PermissionAction.READ},
                new Object[]{USER_UPDATE, "USER", PermissionAction.UPDATE},
                new Object[]{USER_DELETE, "USER", PermissionAction.DELETE},

                new Object[]{ROLE_CREATE, "ROLE", PermissionAction.CREATE},
                new Object[]{ROLE_READ,   "ROLE", PermissionAction.READ},
                new Object[]{ROLE_UPDATE, "ROLE", PermissionAction.UPDATE},
                new Object[]{ROLE_DELETE, "ROLE", PermissionAction.DELETE},
                new Object[]{ROLE_MANAGE, "ROLE", PermissionAction.MANAGE}, // ← qo'shildi

                new Object[]{ACCOUNT_READ,   "ACCOUNT", PermissionAction.READ},
                new Object[]{ACCOUNT_UPDATE, "ACCOUNT", PermissionAction.UPDATE},

                new Object[]{TRANSACTION_READ,   "TRANSACTION", PermissionAction.READ},
                new Object[]{TRANSACTION_CREATE, "TRANSACTION", PermissionAction.CREATE}
        );
        for (Object[] p : perms) {
            String code = (String) p[0];

            if (!permissionRepository.existsByCode(code)) {
                permissionRepository.save(
                        PermissionEntity.builder()
                                .code(code)
                                .resource((String) p[1])
                                .action((PermissionAction) p[2])
                                .active(true)
                                .build()
                );
            }
        }
    }

    private void seedRoles() {

        // USER
        if (!roleRepository.existsByCode("ROLE_USER")) {
            Set<PermissionEntity> perms = new LinkedHashSet<>();
            addPerm(perms,
                    USER_READ,
                    ACCOUNT_READ,
                    TRANSACTION_READ
            );

            roleRepository.save(RoleEntity.builder()
                    .code("ROLE_USER")
                    .nameUz("Foydalanuvchi")
                    .nameEn("User")
                    .nameRu("Пользователь")
                    .roleType(RoleType.SYSTEM)
                    .systemRole(true)
                    .permissions(perms)
                    .build());
        }

        // MODERATOR
        if (!roleRepository.existsByCode("ROLE_MODERATOR")) {
            Set<PermissionEntity> perms = new LinkedHashSet<>();
            addPerm(perms,
                    USER_READ, USER_UPDATE,
                    ACCOUNT_READ, ACCOUNT_UPDATE,
                    TRANSACTION_READ
            );

            roleRepository.save(RoleEntity.builder()
                    .code("ROLE_MODERATOR")
                    .nameUz("Moderator")
                    .nameEn("Moderator")
                    .nameRu("Модератор")
                    .roleType(RoleType.SYSTEM)
                    .systemRole(true)
                    .permissions(perms)
                    .build());
        }

        // ADMIN
        if (!roleRepository.existsByCode("ROLE_ADMIN")) {
            Set<PermissionEntity> perms =
                    new LinkedHashSet<>(permissionRepository.findAll());

            roleRepository.save(RoleEntity.builder()
                    .code("ROLE_ADMIN")
                    .nameUz("Administrator")
                    .nameEn("Admin")
                    .nameRu("Администратор")
                    .roleType(RoleType.SYSTEM)
                    .systemRole(true)
                    .permissions(perms)
                    .build());
        }
    }

    private void addPerm(Set<PermissionEntity> set, String... codes) {
        for (String code : codes) {
            permissionRepository.findByCode(code)
                    .ifPresent(set::add);
        }
    }
}