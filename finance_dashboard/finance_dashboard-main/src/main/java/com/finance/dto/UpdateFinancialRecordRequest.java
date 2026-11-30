package com.finance.dto;

import com.finance.entity.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateFinancialRecordRequest {


    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(
            integer  = 13,
            fraction = 2,
            message  = "Amount must have at most 13 integer digits and 2 decimal places"
    )
    private BigDecimal amount;

    private TransactionType type;


    private Long categoryId;


    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;


    @PastOrPresent(message = "Transaction date cannot be in the future")
    private LocalDate transactionDate;
}