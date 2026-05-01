package com.finflow.user.service.impl;

import com.finflow.user.domain.RoleEntity;
import com.finflow.user.domain.UserEntity;
import com.finflow.user.dto.request.*;
import com.finflow.user.dto.response.PageResponse;
import com.finflow.user.dto.response.UserResponse;
import com.finflow.user.dto.specification.UserSpecification;
import com.finflow.user.exception.ExceptionWithStatusCode;
import com.finflow.user.repository.RefreshTokenRepository;
import com.finflow.user.repository.UserRepository;
import com.finflow.user.service.TokenBlacklistService;
import com.finflow.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    public UserResponse getMe(String username) {
        return toResponse(findByUsername(username));
    }

    @Override
    @Transactional
    public UserResponse updateMe(String username, UpdateProfileRequest request) {
        UserEntity user = findByUsername(username);

        if (StringUtils.hasText(request.getFullName()))
            user.setFullName(request.getFullName());

        if (StringUtils.hasText(request.getPhoneNumber())) {
            boolean phoneTaken = repository.existsByPhoneNumber(request.getPhoneNumber());
            if (phoneTaken && !request.getPhoneNumber().equals(user.getPhoneNumber()))
                throw new ExceptionWithStatusCode(400, "Phone number already in use");
            user.setPhoneNumber(request.getPhoneNumber());
        }
        return toResponse(repository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        UserEntity user = findByUsername(username);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword()))
            throw new ExceptionWithStatusCode(400, "Current password is incorrect");

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword()))
            throw new ExceptionWithStatusCode(400, "New password must be different from current");

        if (!request.getNewPassword().equals(request.getConfirmPassword()))
            throw new ExceptionWithStatusCode(400, "Passwords do not match");

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        // TODO parol o'zgarganda barcha qurilmalardagi  sessionlar yakunlanadi
        revokeAllSessions(user, "password changed");
        repository.save(user);
        log.info("Password changed for user: {}", username);
    }

    @Override
    @Transactional
    public void changePin(String username, ChangePinRequest request) {
        UserEntity user = findByUsername(username);

        if (user.getPinHash() != null) {
            if (request.getCurrentPin() == null ||
                    !passwordEncoder.matches(request.getCurrentPin(), user.getPinHash())) {
                throw new ExceptionWithStatusCode(400, "Current PIN is incorrect");
            }
            if (request.getCurrentPin().equals(request.getNewPin())) {
                throw new ExceptionWithStatusCode(400, "New PIN must be different from current");
            }
        }

        if (request.getNewPin() == null || request.getNewPin().isEmpty()) {
            throw new ExceptionWithStatusCode(400, "New PIN cannot be empty");
        }

        user.setPinHash(passwordEncoder.encode(request.getNewPin()));
        repository.save(user);
        log.info("PIN changed for user: {}", username);
    }

    @Override
    @Transactional
    public void updateTelegramChatId(String username, String chatId) {
        UserEntity user = findByUsername(username);
        user.setTelegramChatId(chatId);
        repository.save(user);
    }

    @Override
    public PageResponse<UserResponse> getAllUsers(UserFilterRequest filter, Pageable pageable) {
        if (pageable.getPageSize() > 100)
            throw new ExceptionWithStatusCode(400, "Page size must not exceed 100");
        Specification<UserEntity> spec = UserSpecification.filter(filter);
        Page<UserResponse> page = repository.findAll(spec, pageable).map(this::toResponse);
        return PageResponse.of(page);
    }

    @Override
    public UserResponse getUserById(Long id) {
        return toResponse(findById(id));
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, AdminUpdateUserRequest request) {
        UserEntity user = findById(id);
        if (StringUtils.hasText(request.getFullName()))
            user.setFullName(request.getFullName());

        if (StringUtils.hasText(request.getEmail())) {
            if (repository.existsByEmail(request.getEmail())
                    && !request.getEmail().equals(user.getEmail()))
                throw new ExceptionWithStatusCode(400, "Email already in use");
            user.setEmail(request.getEmail());
        }

        if (StringUtils.hasText(request.getPhoneNumber())) {
            if (repository.existsByPhoneNumber(request.getPhoneNumber())
                    && !request.getPhoneNumber().equals(user.getPhoneNumber()))
                throw new ExceptionWithStatusCode(400, "Phone number already in use");
            user.setPhoneNumber(request.getPhoneNumber());
        }
        return toResponse(repository.save(user));
    }

    @Override
    @Transactional
    public void lockUser(Long id, LockUserRequest request) {
        UserEntity user = findById(id);
        user.setAccountNonLocked(false);
        user.setLockedUntil(request.getLockedUntil());

        //  TODO :: Lock bo'lganda ham barcha sessionlarni yakunlaymiz
        revokeAllSessions(user, "admin lock: " + request.getReason());
        repository.save(user);
        log.warn("User {} locked until {} — reason: {}", user.getUsername(), request.getLockedUntil(), request.getReason());
    }

    @Override
    @Transactional
    public void unlockUser(Long id) {
        UserEntity user = findById(id);
        user.setAccountNonLocked(true);
        user.setLockedUntil(null);
        user.setFailedLoginAttempts(0);
        repository.save(user);
        log.info("User {} unlocked", user.getUsername());
    }

    @Override
    @Transactional
    public void enableUser(Long id) {
        UserEntity user = findById(id);
        user.setEnabled(true);
        repository.save(user);
    }

    @Override
    @Transactional
    public void disableUser(Long id) {
        UserEntity user = findById(id);
        user.setEnabled(false);

        // TODO Disable bo'lganda ham sessionlarni yakunlaymiz
        revokeAllSessions(user, "admin disable");
        repository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        UserEntity user = findById(id);

        if (user.isDeleted())
            throw new ExceptionWithStatusCode(400, "User already soft-deleted");
        user.setDeleted(true);
        user.setDeletedAt(Instant.now());
        user.setEnabled(false);

        //  TODO O'chirilgan user refresh token bilan tizimga kira olmasligi uchun barcha tokenlarni o'chiramiz.
        revokeAllSessions(user, "soft delete");

        repository.save(user);
        log.warn("User {} soft-deleted", user.getUsername());
    }



    private void revokeAllSessions(UserEntity user, String reason) {
        refreshTokenRepository.deleteAllByUser(user);
        user.setCredentialsChangedAt(Instant.now());
        log.info("All sessions revoked for user={}, reason={}", user.getUsername(), reason);
    }

    private UserEntity findByUsername(String username) {
        return repository.findByUsernameOrEmail(username, username)
                .orElseThrow(() -> new ExceptionWithStatusCode(404, "User not found"));
    }

    private UserEntity findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ExceptionWithStatusCode(404, "User not found"));
    }

    private UserResponse toResponse(UserEntity user) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .username(user.getUsername())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .enabled(user.isEnabled())
                .roles(user.getRoles().stream()
                        .map(RoleEntity::getCode)
                        .collect(Collectors.toCollection(LinkedHashSet::new)))
                .authorities(user.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toCollection(LinkedHashSet::new)))
                .build();
    }
}
