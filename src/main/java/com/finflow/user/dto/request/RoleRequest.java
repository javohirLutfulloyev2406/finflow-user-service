package com.finflow.user.dto.request;

import com.finflow.user.enums.RoleType;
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
public class RoleRequest {

    @NotBlank(message = "Code is required")
    @Pattern(regexp = "^ROLE_[A-Z_]+$", message = "Code must start with ROLE_ and contain only uppercase letters")
    private String code;

    @NotNull(message = "Role type is required")
    private RoleType roleType;

    private String nameUz;
    private String nameEn;
    private String nameRu;
    private String description;
}
