package com.finflow.user.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserFilterRequest {
    private String search;       // username, email, fullName bo'yicha
    private Boolean enabled;
    private Boolean locked;
    private String role;         // ROLE_USER, ROLE_ADMIN...
}
