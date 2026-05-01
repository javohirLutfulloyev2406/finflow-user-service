package com.finflow.user.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LockUserRequest {

    @NotNull
    @Future(message = "Lock until must be a future date")
    private Instant lockedUntil;

    @NotBlank
    @Size(max = 255)
    private String reason;
}