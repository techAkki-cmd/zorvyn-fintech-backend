package com.zorvyn.dashboard_service.service;

import com.zorvyn.dashboard_service.dto.CategoryTotal;
import com.zorvyn.dashboard_service.dto.DashboardSummary;
import com.zorvyn.dashboard_service.dto.MonthlyTrend;
import com.zorvyn.dashboard_service.entity.FinancialRecordView;
import com.zorvyn.dashboard_service.repository.DashboardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    public DashboardSummary getCompanySummary() {
        BigDecimal income = dashboardRepository.calculateTotalIncome();
        BigDecimal expenses = dashboardRepository.calculateTotalExpenses();

        // Handle nulls if the company has no records yet
        income = income != null ? income : BigDecimal.ZERO;
        expenses = expenses != null ? expenses : BigDecimal.ZERO;
        BigDecimal netBalance = income.subtract(expenses);

        List<CategoryTotal> categoryTotals = dashboardRepository.findExpenseTotalsByCategory();

        List<FinancialRecordView> recentActivity = dashboardRepository.findTop3ByOrderByDateDesc();

        List<MonthlyTrend> monthlyTrends = dashboardRepository.findMonthlyTrends();

        return new DashboardSummary(income, expenses, netBalance, categoryTotals,recentActivity,monthlyTrends);
    }
}