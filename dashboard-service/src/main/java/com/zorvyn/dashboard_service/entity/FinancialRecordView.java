package com.zorvyn.dashboard_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "financial_records")
@Getter // Only getters, making this effectively read-only in Java
@SQLRestriction("is_deleted = false")
public class FinancialRecordView {
    @Id
    private UUID id;
    private UUID userId;
    private BigDecimal amount;
    private String type;
    private String category;
    private LocalDate date;
}