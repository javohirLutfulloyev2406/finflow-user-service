package com.finflow.user.controller;

import com.finflow.user.dto.request.*;
import com.finflow.user.dto.response.PageResponse;
import com.finflow.user.dto.response.UserResponse;
import com.finflow.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @GetMapping("/api/v1/users/me")
    public ResponseEntity<UserResponse> getMe(Authentication auth) {
        return ResponseEntity.ok(service.getMe(auth.getName()));
    }

    @PutMapping("/api/v1/users/me")
    public ResponseEntity<UserResponse> updateMe(Authentication auth, @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(service.updateMe(auth.getName(), request));
    }

    @PatchMapping("/api/v1/users/me/password")
    public ResponseEntity<Void> changePassword(Authentication auth, @Valid @RequestBody ChangePasswordRequest request) {
        service.changePassword(auth.getName(), request);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/api/v1/users/me/pin")
    public ResponseEntity<Void> changePin(Authentication auth, @Valid @RequestBody ChangePinRequest request) {
        service.changePin(auth.getName(), request);
        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/api/v1/users/me/telegram")
    public ResponseEntity<Void> updateTelegram(Authentication auth, @Valid @RequestBody TelegramRequest request) {
        service.updateTelegramChatId(auth.getName(), request.getChatId());
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/api/v1/admin/users")
    @PreAuthorize("hasAuthority('USER:READ')")
    public ResponseEntity<PageResponse<UserResponse>> getAllUsers(@Valid @ModelAttribute UserFilterRequest filter, @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(service.getAllUsers(filter, pageable));
    }

    @GetMapping("/api/v1/admin/users/{id}")
    @PreAuthorize("hasAuthority('USER:READ')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getUserById(id));
    }

    @PutMapping("/api/v1/admin/users/{id}")
    @PreAuthorize("hasAuthority('USER:UPDATE')")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody AdminUpdateUserRequest request) {
        return ResponseEntity.ok(service.updateUser(id, request));
    }

    @PostMapping("/api/v1/admin/users/{id}/lock")
    @PreAuthorize("hasAuthority('USER:UPDATE')")
    public ResponseEntity<Void> lockUser(@PathVariable Long id, @Valid @RequestBody LockUserRequest request) {
        service.lockUser(id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/v1/admin/users/{id}/unlock")
    @PreAuthorize("hasAuthority('USER:UPDATE')")
    public ResponseEntity<Void> unlockUser(@PathVariable Long id) {
        service.unlockUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/v1/admin/users/{id}/enable")
    @PreAuthorize("hasAuthority('USER:UPDATE')")
    public ResponseEntity<Void> enableUser(@PathVariable Long id) {
        service.enableUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/v1/admin/users/{id}/disable")
    @PreAuthorize("hasAuthority('USER:UPDATE')")
    public ResponseEntity<Void> disableUser(@PathVariable Long id) {
        service.disableUser(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/v1/admin/users/{id}")
    @PreAuthorize("hasAuthority('USER:DELETE')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}