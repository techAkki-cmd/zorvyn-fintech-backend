package com.zorvyn.finance_service.repository;

import com.zorvyn.finance_service.entity.FinancialRecord;
import com.zorvyn.finance_service.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, UUID> {

    List<FinancialRecord> findByUserId(UUID userId);

    @Query("SELECT f FROM FinancialRecord f WHERE (:type IS NULL OR f.type = :type) " +
            "AND (:category IS NULL OR f.category = :category) " +
            "AND (cast(:date as date) IS NULL OR f.date = :date)")
    Page<FinancialRecord> findFilteredRecords(
            @Param("type") TransactionType type,
            @Param("category") String category,
            @Param("date") LocalDate date,
            Pageable pageable);
}