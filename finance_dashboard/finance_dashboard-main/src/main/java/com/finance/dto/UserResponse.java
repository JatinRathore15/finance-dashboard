package com.finance.dto;

import com.finance.entity.enums.Role;
import com.finance.entity.enums.UserStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {


    private Long id;


    private String name;


    private String email;


    private Role role;


    private UserStatus status;


    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;
}
