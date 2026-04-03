package com.zorvyn.finance_service.service;

import com.zorvyn.finance_service.dto.RecordRequestDto;
import com.zorvyn.finance_service.entity.FinancialRecord;
import com.zorvyn.finance_service.entity.TransactionType;
import com.zorvyn.finance_service.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FinanceService {

    private final FinancialRecordRepository repository;

    public FinancialRecord createRecord(UUID userId, RecordRequestDto dto) {
        FinancialRecord record = FinancialRecord.builder()
                .userId(userId)
                .amount(dto.amount())
                .type(dto.type())
                .category(dto.category())
                .date(dto.date())
                .description(dto.description())
                .build();
        return repository.save(record);
    }

    public List<FinancialRecord> getUserRecords(UUID userId) {
        return repository.findByUserId(userId);
    }

    public void deleteRecord(UUID recordId) {
        // Soft delete handled by @SQLDelete in the entity
        repository.deleteById(recordId);
    }

    // 1. The Filtering Method
    public org.springframework.data.domain.Page<FinancialRecord> getFilteredRecords(TransactionType type, String category,java.time.LocalDate date,org.springframework.data.domain.Pageable pageable) {
        // Changed from financeRepository to repository to match your variable declaration
        return repository.findFilteredRecords(type, category,date,pageable);
    }

    // 2. The Update Method
    @Transactional
    public FinancialRecord updateRecord(UUID id, RecordRequestDto request) {
        // Changed from financeRepository to repository
        FinancialRecord record = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        record.setAmount(request.amount());
        record.setType(request.type());
        record.setCategory(request.category());
        record.setDate(request.date());
        record.setDescription(request.description());

        return repository.save(record);
    }
}