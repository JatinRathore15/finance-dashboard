package com.finance.dto;

import com.finance.entity.enums.TransactionType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class RecordFilterRequest {


    private TransactionType type;


    private Long categoryId;


    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;


    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;


    private String search;


    private int page = 0;


    private int size = 20;


    private String sortBy = "transactionDate";

    private String sortDir = "desc";
}