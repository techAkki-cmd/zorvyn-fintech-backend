package com.zorvyn.dashboard_service.repository;

import com.zorvyn.dashboard_service.dto.CategoryTotal;
import com.zorvyn.dashboard_service.entity.FinancialRecordView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface DashboardRepository extends JpaRepository<FinancialRecordView, UUID> {

    @Query("SELECT SUM(r.amount) FROM FinancialRecordView r WHERE r.type = 'INCOME'")
    BigDecimal calculateTotalIncome();

    @Query("SELECT SUM(r.amount) FROM FinancialRecordView r WHERE r.type = 'EXPENSE'")
    BigDecimal calculateTotalExpenses();

    @Query("SELECT new com.zorvyn.dashboard_service.dto.CategoryTotal(r.category, SUM(r.amount)) " +
            "FROM FinancialRecordView r WHERE r.type = 'EXPENSE' " +
            "GROUP BY r.category ORDER BY SUM(r.amount) DESC")
    List<CategoryTotal> findExpenseTotalsByCategory();

    List<FinancialRecordView> findTop3ByOrderByDateDesc();

    @org.springframework.data.jpa.repository.Query("SELECT new com.zorvyn.dashboard_service.dto.MonthlyTrend(" +
            "MONTH(r.date), YEAR(r.date), " +
            "SUM(CASE WHEN r.type = 'INCOME' THEN r.amount ELSE 0 END), " +
            "SUM(CASE WHEN r.type = 'EXPENSE' THEN r.amount ELSE 0 END)) " +
            "FROM FinancialRecordView r " +
            "GROUP BY MONTH(r.date), YEAR(r.date) " +
            "ORDER BY YEAR(r.date) DESC, MONTH(r.date) DESC")
    java.util.List<com.zorvyn.dashboard_service.dto.MonthlyTrend> findMonthlyTrends();
}