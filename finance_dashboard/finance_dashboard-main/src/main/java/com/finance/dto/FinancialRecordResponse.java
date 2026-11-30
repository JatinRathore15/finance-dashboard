package com.finance.dto;

import com.finance.entity.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialRecordResponse {

    private Long id;


    private BigDecimal amount;

    private TransactionType type;


    private Long categoryId;

    private String categoryName;


    private String description;


    private LocalDate transactionDate;


    private Long createdById;


    private String createdByName;

    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;
}
