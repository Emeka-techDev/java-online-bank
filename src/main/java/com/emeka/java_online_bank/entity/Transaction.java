package com.emeka.java_online_bank.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String transactionId;
    private String transactionType;
    private BigDecimal amount;
    private String status;

    @Builder.Default
    private Boolean isScheduled = false;
    private String receiverAccountNumber;
    private String senderAccountNumber;
    private LocalDateTime scheduledStartTime; // null by default

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ScheduleStatus scheduleStatus = ScheduleStatus.NOT_APPLICABLE;

    @CreationTimestamp
    private LocalDate createdAt;

    @UpdateTimestamp
    private LocalDate modifiedAt;

    @PrePersist
    public void prePersist() {
        if (isScheduled == null) {
            isScheduled = false;
        }

        if (scheduleStatus == null) {
            scheduleStatus = ScheduleStatus.NOT_APPLICABLE;
        }

        if (!isScheduled) {
            scheduledStartTime = null;
        }
    }
}
