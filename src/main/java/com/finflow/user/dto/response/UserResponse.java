package com.finflow.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String fullName;
    private String username;
    private String email;
    private String phoneNumber;
    private boolean enabled;
    private Set<String> roles;        // ["ROLE_USER", "ROLE_ADMIN"]
    private Set<String> authorities;  // ["USER:READ", "ACCOUNT:WRITE", ...]
}