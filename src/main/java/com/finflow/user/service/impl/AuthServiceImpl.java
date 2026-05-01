package com.finflow.user.service.impl;

import com.finflow.user.domain.RefreshTokenEntity;
import com.finflow.user.domain.RoleEntity;
import com.finflow.user.domain.UserEntity;
import com.finflow.user.dto.request.LoginRequest;
import com.finflow.user.dto.request.RefreshTokenRequest;
import com.finflow.user.dto.request.RegisterRequest;
import com.finflow.user.dto.response.AuthResponse;
import com.finflow.user.dto.response.UserResponse;
import com.finflow.user.exception.ExceptionWithStatusCode;
import com.finflow.user.repository.RefreshTokenRepository;
import com.finflow.user.repository.RoleRepository;
import com.finflow.user.repository.UserRepository;
import com.finflow.user.security.jwt.JwtTokenProvider;
import com.finflow.user.service.AuthService;
import com.finflow.user.service.EmailService;
import com.finflow.user.service.OtpService;
import com.finflow.user.service.TokenBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final OtpService otpService;
    private final EmailService emailService;
    private final RedisTemplate<String, String> redisTemplate;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RoleRepository roleRepository;
    private final TokenBlacklistService tokenBlacklistService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.access-token-expiry}")
    private long accessTokenExpiry;

    @Value("${jwt.refresh-token-expiry}")
    private long refreshTokenExpiry;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.password-reset.expiry-minutes}")
    private long resetExpiryMinutes;

    private static final String OTP_RATE_PREFIX = "otp_rate:";
    private static final int OTP_MAX_ATTEMPTS = 3;
    private static final int OTP_WINDOW_SECS = 300;
    private static final String RESET_PREFIX = "reset:";


    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername()))
            throw new ExceptionWithStatusCode(400, "Username already taken");
        if (userRepository.existsByEmail(request.getEmail()))
            throw new ExceptionWithStatusCode(400, "Email already registered");
        if (request.getPhoneNumber() != null &&
                userRepository.existsByPhoneNumber(request.getPhoneNumber()))
            throw new ExceptionWithStatusCode(400, "Phone number already registered");

        UserEntity user = UserEntity.builder()
                .fullName(request.getFullName())
                .username(request.getUsername())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(false)
                .build();

        RoleEntity userRole = roleRepository.findByCode("ROLE_USER")
                .orElseThrow(() -> new ExceptionWithStatusCode(500,
                        "Default role not found. Check DataInitializer."));
        user.getRoles().add(userRole);

        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Duplicate registration attempt for email={}", request.getEmail());
            throw new ExceptionWithStatusCode(409, "Username or email already taken");
        }

        log.info("New user registered: {}", user.getUsername());

        //  TODO :: OTP yuboramiz — email tasdiqlanmaguncha token yo'q
        String otp = otpService.generateAndSaveOtp(user.getEmail());
        emailService.sendOtpEmail(user.getEmail(), otp);


        return null;
    }


    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Optional<UserEntity> userOpt = userRepository.findByUsernameOrEmail(request.getLogin(), request.getLogin());

        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getLogin(), request.getPassword()));
        } catch (BadCredentialsException e) {
            userOpt.ifPresent(this::incrementFailedAttempts);
            throw new ExceptionWithStatusCode(401, "Invalid credentials", e);
        } catch (LockedException e) {
            throw new ExceptionWithStatusCode(423, "Account is locked. Try again later", e);
        }

        UserEntity user = userOpt.orElseThrow(() -> new ExceptionWithStatusCode(404, "User not found"));
        userRepository.resetLoginAttempts(user.getId());
        return buildAuthResponse(user);
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshTokenEntity refreshToken = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() -> new ExceptionWithStatusCode(401, "Invalid refresh token"));

        if (refreshToken.isRevoked() || refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new ExceptionWithStatusCode(401,
                    "Refresh token expired or revoked. Please login again");
        }

        UserEntity user = refreshToken.getUser();
        refreshTokenRepository.delete(refreshToken);
        return buildAuthResponse(user);
    }

    @Override
    @Transactional
    public void logout(String accessToken, String refreshToken) {

        /** 1. Access token ni blacklist ga qo'shamiz — token muddati tugaguncha ishlamaydi.2. Refresh token ni revoke qilamiz **/

        long remainingMillis = jwtTokenProvider.getRemainingMillis(accessToken);
        if (remainingMillis > 0) {
            tokenBlacklistService.blacklistToken(accessToken, remainingMillis);
            log.info("Access token blacklisted, remaining={}ms", remainingMillis);
        }
        refreshTokenRepository.findByToken(refreshToken).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });

        log.info("User logged out successfully");
    }

    @Override
    public void sendOtp(String email) {
        userRepository.findByEmail(email)
                .orElseThrow(() -> new ExceptionWithStatusCode(404, "User not found"));
        checkOtpRateLimit(email);
        String otp = otpService.generateAndSaveOtp(email);
        emailService.sendOtpEmail(email, otp);
        log.info("OTP sent to: {}", email);
    }

    @Override
    @Transactional
    public AuthResponse verifyEmail(String email, String otp) {
        checkOtpRateLimit("verify:" + email);

        if (!otpService.verifyOtp(email, otp)) {
            throw new ExceptionWithStatusCode(400, "Invalid or expired OTP");
        }
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ExceptionWithStatusCode(404, "User not found"));

        user.setEnabled(true);
        userRepository.save(user);
        otpService.deleteOtp(email);
        redisTemplate.delete(OTP_RATE_PREFIX + "verify:" + email);

        return buildAuthResponse(user);
    }

    @Override
    public void forgotPassword(String email) {
        Optional<UserEntity> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            log.info("Forgot password requested for unknown email: {}", email);
            return;
        }

        String token = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(
                RESET_PREFIX + token,
                email,
                resetExpiryMinutes,
                TimeUnit.MINUTES);

        String resetLink = baseUrl + "/api/v1/auth/reset-password?token=" + token;
        emailService.sendPasswordResetEmail(email, resetLink);
        log.info("Password reset link sent to: {}", email);
    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        String key = RESET_PREFIX + token;
        String email = redisTemplate.opsForValue().get(key);

        if (email == null)
            throw new ExceptionWithStatusCode(400, "Invalid or expired reset token");

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ExceptionWithStatusCode(404, "User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        redisTemplate.delete(key);
        revokeAllUserTokens(user, "password reset");
        log.info("Password reset for: {}", email);
    }

    private AuthResponse buildAuthResponse(UserEntity user) {
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        RefreshTokenEntity tokenEntity = RefreshTokenEntity.builder()
                .token(refreshToken)
                .user(user)
                .expiresAt(Instant.now().plusMillis(refreshTokenExpiry))
                .build();
        refreshTokenRepository.save(tokenEntity);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .accessTokenExpiresIn(accessTokenExpiry / 1000)
                .user(toUserResponse(user))
                .build();
    }


    private void revokeAllUserTokens(UserEntity user, String reason) {
        refreshTokenRepository.deleteAllByUser(user);
        user.setCredentialsChangedAt(Instant.now());
        userRepository.save(user);
        log.info("All tokens revoked for user={}, reason={}", user.getUsername(), reason);
    }


    private void checkOtpRateLimit(String key) {
        String redisKey = OTP_RATE_PREFIX + key;
        Long count = redisTemplate.opsForValue().increment(redisKey);

        if (count == 1) {
            redisTemplate.expire(redisKey, OTP_WINDOW_SECS, TimeUnit.SECONDS);
        }

        if (count > OTP_MAX_ATTEMPTS) {
            throw new ExceptionWithStatusCode(429,
                    "Too many OTP requests. Please wait 5 minutes and try again.");
        }
    }

    private void incrementFailedAttempts(UserEntity user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);
        if (attempts >= 5) {
            user.setLockedUntil(Instant.now().plusSeconds(1800));
            log.warn("User {} locked after {} failed attempts",
                    user.getUsername(), attempts);
        }
        userRepository.save(user);
    }

    private UserResponse toUserResponse(UserEntity user) {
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
