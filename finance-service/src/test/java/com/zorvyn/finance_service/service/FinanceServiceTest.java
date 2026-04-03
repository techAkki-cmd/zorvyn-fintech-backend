package com.zorvyn.finance_service.service;

import com.zorvyn.finance_service.dto.RecordRequestDto;
import com.zorvyn.finance_service.entity.FinancialRecord;
import com.zorvyn.finance_service.entity.TransactionType;
import com.zorvyn.finance_service.repository.FinancialRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinanceServiceTest {

    // @Mock creates a "fake" database so we don't accidentally save test data
    @Mock
    private FinancialRecordRepository repository;

    // @InjectMocks injects our fake database into the real service
    @InjectMocks
    private FinanceService financeService;

    @Test
    void testCreateRecord_Success() {
        // 1. Arrange (Set up the fake user, input data, and expected output)
        UUID testUserId = UUID.randomUUID();

        // This is the DTO the user sends
        RecordRequestDto requestDto = new RecordRequestDto(
                new BigDecimal("150.00"),
                TransactionType.EXPENSE,
                "Software",
                LocalDate.now(),
                "AWS Bill"
        );

        // This is what the database SHOULD return after saving
        FinancialRecord mockSavedRecord = FinancialRecord.builder()
                .id(UUID.randomUUID())
                .userId(testUserId)
                .amount(new BigDecimal("150.00"))
                .type(TransactionType.EXPENSE)
                .category("Software")
                .date(LocalDate.now())
                .description("AWS Bill")
                .build();

        // Tell Mockito: "When the service tries to save, just return this mock record"
        when(repository.save(any(FinancialRecord.class))).thenReturn(mockSavedRecord);

        // 2. Act (Actually call the method we are testing)
        FinancialRecord result = financeService.createRecord(testUserId, requestDto);

        // 3. Assert (Check if the method did its job correctly)
        assertNotNull(result);
        assertEquals(new BigDecimal("150.00"), result.getAmount());
        assertEquals("Software", result.getCategory());

        // Verify that the repository.save() method was called exactly ONE time
        verify(repository, times(1)).save(any(FinancialRecord.class));
    }
}