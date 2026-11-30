package com.finance.service;

import com.finance.dto.DashboardSummaryResponse;

import java.time.LocalDate;

public interface DashboardService {


    DashboardSummaryResponse getSummary(LocalDate from, LocalDate to);
}

