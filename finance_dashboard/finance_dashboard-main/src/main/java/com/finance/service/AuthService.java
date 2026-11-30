package com.finance.service;


import com.finance.dto.AuthResponse;
import com.finance.dto.LoginRequest;
import com.finance.dto.SignupRequest;

public interface AuthService {

    AuthResponse signup(SignupRequest request);
    AuthResponse login(LoginRequest request);
}

