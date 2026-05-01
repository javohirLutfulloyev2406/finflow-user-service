package com.finflow.user.dto.response;

import com.finflow.user.enums.PermissionAction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionResponse {
    private Long id;
    private String code;
    private String resource;
    private PermissionAction action;
    private String description;
    private boolean active;
}