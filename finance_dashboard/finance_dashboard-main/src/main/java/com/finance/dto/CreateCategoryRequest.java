package com.finance.dto;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import jakarta.validation.constraints.Size;

@Data
public class CreateCategoryRequest {

    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @Size(max = 255, message = "Description must be at most 255 characters")
    private String description;
}
