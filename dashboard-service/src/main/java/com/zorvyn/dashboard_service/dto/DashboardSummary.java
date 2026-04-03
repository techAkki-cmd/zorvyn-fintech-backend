package com.zorvyn.dashboard_service.dto;

import com.zorvyn.dashboard_service.entity.FinancialRecordView;
import java.math.BigDecimal;
import java.util.List;


public record DashboardSummary(
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal netBalance,
        List<CategoryTotal> expenseByCategory,
        List<FinancialRecordView> recentActivity,
        List<MonthlyTrend> monthlyTrends
) {}