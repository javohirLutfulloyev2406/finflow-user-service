package com.finflow.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "Login (username or email) is required")
    private String login;

    @NotBlank(message = "Password is required")
    private String password;
}
