package com.emeka.java_online_bank.dto.Request;

import com.emeka.java_online_bank.entity.ScheduleStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScheduleTransferRequest {
    private BigDecimal amount;
    private String transactionType;
    private String status;
    private Boolean isScheduled;
    private String receiverAccountNumber;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime scheduledStartTime; // null by default
    private ScheduleStatus scheduleStatus;
}
