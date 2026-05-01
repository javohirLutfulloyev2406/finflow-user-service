package com.finflow.user.service;

import com.finflow.user.dto.request.*;
import com.finflow.user.dto.response.PageResponse;
import com.finflow.user.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse getMe(String username);
    UserResponse updateMe(String username, UpdateProfileRequest request);
    void changePassword(String username, ChangePasswordRequest request);
    void changePin(String username, ChangePinRequest request);
    void updateTelegramChatId(String username, String chatId);

    PageResponse<UserResponse> getAllUsers(UserFilterRequest filter, Pageable pageable);
    UserResponse getUserById(Long id);
    UserResponse updateUser(Long id, AdminUpdateUserRequest request);
    void lockUser(Long id, LockUserRequest request);
    void unlockUser(Long id);
    void enableUser(Long id);
    void disableUser(Long id);
    void deleteUser(Long id);
}