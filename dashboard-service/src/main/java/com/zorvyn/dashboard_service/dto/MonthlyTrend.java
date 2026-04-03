package com.zorvyn.dashboard_service.dto;

import java.math.BigDecimal;

public record MonthlyTrend(
        int month,
        int year,
        BigDecimal totalIncome,
        BigDecimal totalExpenses
) {}