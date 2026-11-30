package com.finance.service;

import com.finance.dto.CreateUserRequest;
import com.finance.dto.PageResponse;
import com.finance.dto.UpdateUserRequest;
import com.finance.dto.UserResponse;
import com.finance.entity.User;
import com.finance.entity.enums.Role;
import com.finance.entity.enums.UserStatus;
import com.finance.exception.BadRequestException;
import com.finance.exception.DuplicateResourceException;
import com.finance.exception.ResourceNotFoundException;
import com.finance.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;



    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "A user with email '" + request.getEmail() + "' already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))  // BCrypt hash
                .role(request.getRole())
                .status(UserStatus.ACTIVE)
                .build();

        User saved = userRepository.save(user);
        log.info("Created new user id={} email={} role={}", saved.getId(), saved.getEmail(), saved.getRole());
        return toResponse(saved);
    }



    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(Role role, UserStatus status, int page, int size) {
        // Cap page size to prevent expensive queries
        int cappedSize = Math.min(size, 100);
        PageRequest pageRequest = PageRequest.of(page, cappedSize, Sort.by("createdAt").descending());

        Page<User> result;
        if (role != null && status != null) {
            result = userRepository.findByRoleAndStatus(role, status, pageRequest);
        } else if (role != null) {
            result = userRepository.findByRole(role, pageRequest);
        } else if (status != null) {
            result = userRepository.findByStatus(status, pageRequest);
        } else {
            result = userRepository.findAll(pageRequest);
        }

        return PageResponse.from(result.map(this::toResponse));
    }



    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findOrThrow(id);

        // Only update fields that were explicitly provided (null = keep existing)
        if (request.getName() != null)   user.setName(request.getName());
        if (request.getRole() != null)   user.setRole(request.getRole());
        if (request.getStatus() != null) user.setStatus(request.getStatus());

        User saved = userRepository.save(user);
        log.info("Updated user id={}", id);
        return toResponse(saved);
    }



    @Override
    @Transactional
    public void deactivateUser(Long id, Long requestingUserId) {
        if (id.equals(requestingUserId)) {
            throw new BadRequestException("You cannot deactivate your own account");
        }
        User user = findOrThrow(id);
        user.setStatus(UserStatus.INACTIVE);
        userRepository.save(user);
        log.info("Deactivated user id={}", id);
    }

    @Override
    @Transactional
    public void activateUser(Long id) {
        User user = findOrThrow(id);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        log.info("Activated user id={}", id);
    }



    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }


    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
