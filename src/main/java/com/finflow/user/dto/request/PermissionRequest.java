package com.finflow.user.dto.request;

import com.finflow.user.enums.PermissionAction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionRequest {

    @NotBlank(message = "Code is required")
    @Pattern(regexp = "^[A-Z]+:[A-Z]+$", message = "Code format must be RESOURCE:ACTION (e.g. USER:READ)")
    private String code;

    @NotBlank(message = "Resource is required")
    private String resource;

    @NotNull(message = "Action is required")
    private PermissionAction action;

    private String description;
}
