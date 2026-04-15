package com.emeka.java_online_bank.dto.Response;

import com.emeka.java_online_bank.entity.ScheduleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data

public class ScheduledTransactionDto {
    private String transactionType;
    private BigDecimal amount;
    private String receiverAccountNumber;
    private String senderAccountNumber;
    private Boolean isScheduled;
    private LocalDateTime scheduledStartTime; // null by default
    private ScheduleStatus scheduleStatus = ScheduleStatus.UNPAID;
}
