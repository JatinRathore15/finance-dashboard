package com.finance.dto;

import com.finance.entity.enums.Role;
import com.finance.entity.enums.UserStatus;
import lombok.*;

import jakarta.validation.constraints.Size;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {


    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;


    private Role role;


    private UserStatus status;
}