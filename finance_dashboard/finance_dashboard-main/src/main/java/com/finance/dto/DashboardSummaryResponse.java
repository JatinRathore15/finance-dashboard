package com.finance.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {


    private BigDecimal totalIncome;


    private BigDecimal totalExpenses;


    private BigDecimal netBalance;


    private long totalRecords;


    private List<CategoryTotalResponse> incomeByCategory;


    private List<CategoryTotalResponse> expenseByCategory;


    private List<FinancialRecordResponse> recentActivity;


    private List<MonthlyTrendResponse> monthlyTrends;


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryTotalResponse {


        private String categoryName;


        private BigDecimal total;
    }


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyTrendResponse {

        private int year;

        private int month;


        private String monthLabel;


        private BigDecimal income;

        private BigDecimal expenses;


        private BigDecimal net;
    }
}