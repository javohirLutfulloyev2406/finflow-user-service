package com.finflow.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminUpdateUserRequest {

    @Size(min = 2, max = 100)
    private String fullName;

    @Email
    private String email;

    @Pattern(regexp = "^\\+998[0-9]{9}$")
    private String phoneNumber;
}