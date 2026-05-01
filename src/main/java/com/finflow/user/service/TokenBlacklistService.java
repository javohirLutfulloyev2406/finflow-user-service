package com.finflow.user.service;


public interface TokenBlacklistService {
    void blacklistToken(String token, long expirationMillis);
    boolean isBlacklisted(String token);
}
