package com.emeka.java_online_bank.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "scheduled_transactions")
public class ScheduledTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String transactionId;
    private String receiverAccountNumber;
    private String senderAccountNumber;
    private LocalDateTime scheduledStartTime;
    private ScheduleStatus scheduleStatus;
}
