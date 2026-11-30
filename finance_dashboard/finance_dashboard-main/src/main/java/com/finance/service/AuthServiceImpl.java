package com.finance.service;

import com.finance.dto.AuthResponse;
import com.finance.dto.LoginRequest;
import com.finance.dto.SignupRequest;
import com.finance.entity.User;
import com.finance.entity.enums.Role;
import com.finance.entity.enums.UserStatus;
import com.finance.exception.DuplicateResourceException;
import com.finance.repository.UserRepository;
import com.finance.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService    userDetailsService;
    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final JwtUtils              jwtUtils;


    @Override
    @Transactional
    public AuthResponse signup(SignupRequest request) {

        // Step 1 — Guard against duplicate email
        if (userRepository.existsByEmail(request.getEmail().toLowerCase())) {
            throw new DuplicateResourceException(
                    "An account with email '" + request.getEmail() + "' already exists. "
                            + "Please log in or use a different email."
            );
        }

        // Step 2 — Hash the password before persisting
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        // Step 3 — Build and save the new User entity
        User newUser = User.builder()
                .name(request.getName().trim())
                .email(request.getEmail().toLowerCase().trim())  // normalise email
                .password(hashedPassword)
                .role(Role.VIEWER)
                .status(UserStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(newUser);
        log.info("New user registered: id={}, email={}, role={}",
                savedUser.getId(), savedUser.getEmail(), savedUser.getRole());

        // Step 4 — Generate a JWT token so the user is logged in immediately
        String token = generateTokenForUser(savedUser);

        // Step 5 — Return the token alongside basic user info
        return buildAuthResponse(savedUser, token);
    }


    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        // Step 1 — Delegate authentication to Spring Security
        //   Internally: loads UserDetails → verifies BCrypt hash → checks isEnabled()
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().toLowerCase().trim(),
                        request.getPassword()
                )
        );

        // Step 2 — Load the full User entity (we need id and role for the token)
        User user = userRepository
                .findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found after successful authentication: " + request.getEmail()
                ));

        // Step 3 — Generate JWT using the authenticated principal's UserDetails
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtils.generateToken(userDetails, user.getId(), user.getRole().name());

        log.info("User '{}' logged in with role {}", user.getEmail(), user.getRole());

        // Step 4 — Return token + user info
        return buildAuthResponse(user, token);
    }


    private String generateTokenForUser(User user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        return jwtUtils.generateToken(userDetails, user.getId(), user.getRole().name());
    }


    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}