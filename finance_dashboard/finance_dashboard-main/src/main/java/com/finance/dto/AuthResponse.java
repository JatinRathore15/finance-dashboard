package com.finance.dto;

import com.finance.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;


    @Builder.Default
    private String tokenType = "Bearer";


    private Long userId;

    private String name;


    private String email;


    private Role role;
}