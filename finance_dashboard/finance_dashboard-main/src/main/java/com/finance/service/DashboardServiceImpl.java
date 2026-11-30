package com.finance.service;

import com.finance.dto.DashboardSummaryResponse;
import com.finance.dto.FinancialRecordResponse;
import com.finance.entity.enums.TransactionType;
import com.finance.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardServiceImpl implements DashboardService {

    private static final int RECENT_ACTIVITY_LIMIT = 10;
    private final FinancialRecordRepository recordRepository;
    private final FinancialRecordServiceImpl recordService; // reuse toResponse mapper

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(LocalDate from, LocalDate to) {
        // Default trend window: last 12 months
        LocalDate effectiveTo   = (to   != null) ? to   : LocalDate.now();
        LocalDate effectiveFrom = (from != null) ? from : effectiveTo.minusMonths(11).withDayOfMonth(1);


        BigDecimal totalIncome   = recordRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(TransactionType.EXPENSE);
        BigDecimal netBalance    = totalIncome.subtract(totalExpenses);
        long totalRecords        = recordRepository.count();


        List<DashboardSummaryResponse.CategoryTotalResponse> incomeByCategory  = toCategoryTotals(
                recordRepository.sumByCategoryAndType(TransactionType.INCOME));
        List<DashboardSummaryResponse.CategoryTotalResponse> expenseByCategory = toCategoryTotals(
                recordRepository.sumByCategoryAndType(TransactionType.EXPENSE));


        List<FinancialRecordResponse> recentActivity = recordRepository
                .findRecentRecords(PageRequest.of(0, RECENT_ACTIVITY_LIMIT))
                .stream()
                .map(recordService::toResponse)
                .collect(Collectors.toList());

        List<DashboardSummaryResponse.MonthlyTrendResponse> monthlyTrends = buildMonthlyTrends(
                effectiveFrom, effectiveTo);

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .totalRecords(totalRecords)
                .incomeByCategory(incomeByCategory)
                .expenseByCategory(expenseByCategory)
                .recentActivity(recentActivity)
                .monthlyTrends(monthlyTrends)
                .build();
    }




    private List<DashboardSummaryResponse.CategoryTotalResponse> toCategoryTotals(List<Object[]> rows) {
        return rows.stream()
                .map(row -> DashboardSummaryResponse.CategoryTotalResponse.builder()
                        .categoryName(row[0] != null ? (String) row[0] : "Uncategorized")
                        .total((BigDecimal) row[1])
                        .build())
                .collect(Collectors.toList());
    }


    private List<DashboardSummaryResponse.MonthlyTrendResponse> buildMonthlyTrends(LocalDate from, LocalDate to) {
        // Step 1: build a map keyed by "YYYY-MM" → blank trend object
        Map<String, DashboardSummaryResponse.MonthlyTrendResponse> trendMap = new LinkedHashMap<>();
        LocalDate cursor = from.withDayOfMonth(1);
        while (!cursor.isAfter(to)) {
            String key = cursor.getYear() + "-" + String.format("%02d", cursor.getMonthValue());
            trendMap.put(key, DashboardSummaryResponse.MonthlyTrendResponse.builder()
                    .year(cursor.getYear())
                    .month(cursor.getMonthValue())
                    .monthLabel(Month.of(cursor.getMonthValue())
                            .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                            + " " + cursor.getYear())
                    .income(BigDecimal.ZERO)
                    .expenses(BigDecimal.ZERO)
                    .net(BigDecimal.ZERO)
                    .build());
            cursor = cursor.plusMonths(1);
        }

        // Step 2: fill in actual DB values
        List<Object[]> rows = recordRepository.monthlyTrends(from, to);
        for (Object[] row : rows) {
            int year     = ((Number) row[0]).intValue();
            int month    = ((Number) row[1]).intValue();
            String type  = row[2].toString();
            BigDecimal total = (BigDecimal) row[3];
            String key = year + "-" + String.format("%02d", month);

            DashboardSummaryResponse.MonthlyTrendResponse trend = trendMap.get(key);
            if (trend == null) continue;

            if (TransactionType.INCOME.name().equals(type)) {
                trend.setIncome(total);
            } else {
                trend.setExpenses(total);
            }
            trend.setNet(trend.getIncome().subtract(trend.getExpenses()));
        }

        return new ArrayList<>(trendMap.values());
    }
}
