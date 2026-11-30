package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.AuthResponse;
import com.finance.dto.LoginRequest;
import com.finance.dto.SignupRequest;
import com.finance.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(
        name        = "Authentication",
        description = "Public endpoints for user registration and login. No token required."
)
public class AuthController {

    private final AuthService authService;


    @PostMapping("/signup")
    @Operation(
            summary     = "Register a new account",
            description = """
            Creates a new user account and returns a JWT access token immediately.
            
            **Role**: New users always receive the `VIEWER` role.
            An Admin can upgrade the role via `PUT /users/{id}`.
            
            **Password rules**: min 8 characters, must include uppercase,
            lowercase, digit, and special character (@$!%*?&).
            """
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description  = "Account created — returns a JWT token",
                    content      = @Content(
                            mediaType = "application/json",
                            examples  = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Account created successfully",
                      "data": {
                        "accessToken": "eyJhbGci...",
                        "tokenType":   "Bearer",
                        "userId":      5,
                        "name":        "Jane Doe",
                        "email":       "jane@example.com",
                        "role":        "VIEWER"
                      }
                    }
                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description  = "Validation failed (missing field, weak password, invalid email)",
                    content      = @Content(
                            mediaType = "application/json",
                            examples  = @ExampleObject(value = """
                    {
                      "status": 400,
                      "error":  "Bad Request",
                      "message": "Validation failed. Please check the field errors.",
                      "fieldErrors": {
                        "password": "Password must contain at least one uppercase letter, ...",
                        "email":    "Must be a valid email address"
                      }
                    }
                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description  = "Email already registered",
                    content      = @Content(
                            mediaType = "application/json",
                            examples  = @ExampleObject(value = """
                    {
                      "status":  409,
                      "error":   "Conflict",
                      "message": "An account with email 'jane@example.com' already exists."
                    }
                    """)
                    )
            )
    })
    public ResponseEntity<ApiResponse<AuthResponse>> signup(
            @Valid @RequestBody SignupRequest request) {

        AuthResponse response = authService.signup(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account created successfully", response));
    }

    @PostMapping("/login")
    @Operation(
            summary     = "Login to an existing account",
            description = """
            Authenticates the user and returns a JWT access token.
            
            Use the returned `accessToken` in the `Authorization` header
            of all subsequent protected requests:
            ```
            Authorization: Bearer <accessToken>
            ```
            """
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description  = "Login successful — returns a JWT token",
                    content      = @Content(
                            mediaType = "application/json",
                            examples  = @ExampleObject(value = """
                    {
                      "success": true,
                      "message": "Login successful",
                      "data": {
                        "accessToken": "eyJhbGci...",
                        "tokenType":   "Bearer",
                        "userId":      1,
                        "name":        "System Admin",
                        "email":       "admin@finance.com",
                        "role":        "ADMIN"
                      }
                    }
                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description  = "Invalid credentials or account inactive",
                    content      = @Content(
                            mediaType = "application/json",
                            examples  = @ExampleObject(value = """
                    {
                      "status":  401,
                      "error":   "Unauthorized",
                      "message": "Invalid email or password"
                    }
                    """)
                    )
            )
    })
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
}