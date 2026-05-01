package com.finflow.user.service.impl;

import com.finflow.user.domain.PermissionEntity;
import com.finflow.user.domain.RoleEntity;
import com.finflow.user.domain.UserEntity;
import com.finflow.user.dto.request.RoleRequest;
import com.finflow.user.dto.response.PermissionResponse;
import com.finflow.user.dto.response.RoleResponse;
import com.finflow.user.enums.RoleType;
import com.finflow.user.exception.ExceptionWithStatusCode;
import com.finflow.user.repository.PermissionRepository;
import com.finflow.user.repository.RoleRepository;
import com.finflow.user.repository.UserRepository;
import com.finflow.user.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository repository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private static final String PROTECTED_ROLE_CODE = "ROLE_SUPER_ADMIN";

    @Override
    @Transactional
    public RoleResponse create(RoleRequest request) {
        if (repository.existsByCode(request.getCode()))
            throw new ExceptionWithStatusCode(400, "Role already exists: " + request.getCode());

        RoleEntity role = RoleEntity.builder()
                .code(request.getCode().toUpperCase())
                .nameUz(request.getNameUz())
                .nameEn(request.getNameEn())
                .nameRu(request.getNameRu())
                .description(request.getDescription())
                .roleType(request.getRoleType())
                .systemRole(false)
                .build();
        return toResponse(repository.save(role));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        RoleEntity role = findRoleById(id);

        if (role.isSystemRole())
            throw new ExceptionWithStatusCode(403, "System roles cannot be deleted");
        repository.delete(role);
    }


    @Override
    @Transactional
    public RoleResponse addPermission(Long roleId, Long permissionId) {
        RoleEntity role = findRoleById(roleId);

        // TODO:: systemRole ga permission qo'shish/olish ham cheklaymiz.

        if (role.isSystemRole())
            throw new ExceptionWithStatusCode(403,
                    "Permissions of system roles cannot be modified");

        PermissionEntity permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ExceptionWithStatusCode(404, "Permission not found"));

        role.getPermissions().add(permission);
        return toResponse(repository.save(role));
    }

    @Override
    @Transactional
    public RoleResponse removePermission(Long roleId, Long permissionId) {
        RoleEntity role = findRoleById(roleId);

        if (role.isSystemRole())
            throw new ExceptionWithStatusCode(403,
                    "Permissions of system roles cannot be modified");

        role.getPermissions().removeIf(p -> p.getId().equals(permissionId));
        return toResponse(repository.save(role));
    }

    @Override
    @Transactional
    public void assignRoleToUser(Long userId, Long roleId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ExceptionWithStatusCode(404, "User not found"));
        RoleEntity role = findRoleById(roleId);
        if (PROTECTED_ROLE_CODE.equals(role.getCode())) {
            throw new ExceptionWithStatusCode(403,
                    "Cannot assign protected role: " + role.getCode());
        }

        if (RoleType.SYSTEM.equals(role.getRoleType())) {
            requireSuperAdmin();
        }

        if (user.getRoles().contains(role))
            throw new ExceptionWithStatusCode(400, "User already has this role");

        user.getRoles().add(role);
        userRepository.save(user);
        log.info("Role {} assigned to user {} by {}", role.getCode(), user.getUsername(), currentUsername());
    }

    @Override
    @Transactional
    public void revokeRoleFromUser(Long userId, Long roleId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ExceptionWithStatusCode(404, "User not found"));

        RoleEntity role = findRoleById(roleId);

        // TODO:: ROLE_USER ni (asosiy rol) ham revoke qilish mumkin bo'lmasligi kerak.Foydalanuvchi hech qanday rolsiz qolmasligi uchun:

        if ("ROLE_USER".equals(role.getCode()) && user.getRoles().size() == 1)
            throw new ExceptionWithStatusCode(400,
                    "Cannot revoke the only role from user. Assign another role first.");

        boolean removed = user.getRoles().removeIf(r -> r.getId().equals(roleId));
        if (!removed)
            throw new ExceptionWithStatusCode(400, "User does not have this role");

        userRepository.save(user);
        log.info("Role {} revoked from user {} by {}", role.getCode(), user.getUsername(), currentUsername());
    }

    @Override
    public RoleResponse getById(Long id) {
        return toResponse(findRoleById(id));
    }

    @Override
    public List<RoleResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    private RoleEntity findRoleById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ExceptionWithStatusCode(404, "Role not found"));
    }

    private void requireSuperAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
        if (!isSuperAdmin)
            throw new ExceptionWithStatusCode(403,
                    "Only SUPER_ADMIN can assign system-level roles");
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "unknown";
    }

    private RoleResponse toResponse(RoleEntity role) {
        return RoleResponse.builder()
                .id(role.getId())
                .code(role.getCode())
                .nameUz(role.getNameUz())
                .nameEn(role.getNameEn())
                .nameRu(role.getNameRu())
                .description(role.getDescription())
                .roleType(role.getRoleType())
                .systemRole(role.isSystemRole())
                .permissions(role.getPermissions().stream()
                        .map(p -> PermissionResponse.builder()
                                .id(p.getId())
                                .code(p.getCode())
                                .resource(p.getResource())
                                .action(p.getAction())
                                .active(p.isActive())
                                .build())
                        .collect(Collectors.toCollection(LinkedHashSet::new)))
                .build();
    }
}