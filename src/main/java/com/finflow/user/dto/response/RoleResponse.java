package com.finflow.user.dto.response;

import com.finflow.user.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponse {
    private Long id;
    private String code;
    private String nameUz;
    private String nameEn;
    private String nameRu;
    private String description;
    private RoleType roleType;
    private boolean systemRole;
    private Set<PermissionResponse> permissions;
}