package com.emeka.java_online_bank.repository;

import com.emeka.java_online_bank.entity.ScheduleStatus;
import com.emeka.java_online_bank.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, String> {
    List<Transaction> findByIsScheduledTrueAndScheduleStatus(ScheduleStatus status);

    @Query("SELECT t FROM Transaction t WHERE " +
            "(t.senderAccountNumber = :accountNumber OR t.receiverAccountNumber = :accountNumber) " +
            "AND t.createdAt BETWEEN :start AND :end")
    List<Transaction> findBySenderOrReceiverAndDateRange(
            @Param("accountNumber") String sender,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);
}
