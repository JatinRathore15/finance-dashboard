package com.finance.service;

import com.finance.dto.CreateUserRequest;
import com.finance.dto.PageResponse;
import com.finance.dto.UpdateUserRequest;
import com.finance.dto.UserResponse;
import com.finance.entity.enums.Role;
import com.finance.entity.enums.UserStatus;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    UserResponse getUserById(Long id);

    PageResponse<UserResponse> getAllUsers(Role role, UserStatus status, int page, int size);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void deactivateUser(Long id, Long requestingUserId);

    void activateUser(Long id);
}
