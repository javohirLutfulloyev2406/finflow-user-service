package com.finflow.user.service;

public interface RateLimitService {
    boolean isAllowed(String key);
}
