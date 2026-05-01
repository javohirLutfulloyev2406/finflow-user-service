package com.finflow.user.service;

import com.finflow.user.dto.request.RoleRequest;
import com.finflow.user.dto.response.RoleResponse;

import java.util.List;

public interface RoleService {
    RoleResponse create(RoleRequest request);
    RoleResponse getById(Long id);
    List<RoleResponse> getAll();
    RoleResponse addPermission(Long roleId, Long permissionId);
    RoleResponse removePermission(Long roleId, Long permissionId);
    void assignRoleToUser(Long userId, Long roleId);
    void revokeRoleFromUser(Long userId, Long roleId);
    void delete(Long id);
}