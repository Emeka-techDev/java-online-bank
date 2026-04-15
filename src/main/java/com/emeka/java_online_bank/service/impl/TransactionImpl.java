package com.emeka.java_online_bank.service.impl;

import com.emeka.java_online_bank.dto.Response.ScheduledTransactionDto;
import com.emeka.java_online_bank.dto.Response.TransactionDto;
import com.emeka.java_online_bank.entity.Transaction;
import com.emeka.java_online_bank.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransactionImpl implements TransactionService{

    @Autowired
    TransactionRepository transactionRepository;

    @Override
    public void saveTransaction(TransactionDto transactionDto) {
       Transaction  transaction = Transaction.builder()
                .transactionType(transactionDto.getTransactionType())
                .senderAccountNumber(transactionDto.getSenderAccountNumber())
                .receiverAccountNumber(transactionDto.getReceiverAccountNumber())
                .amount(transactionDto.getAmount())
                .status("SUCCESS")
                .build();

       transactionRepository.save(transaction);

       System.out.println("Transaction saved successfully");

    }

    @Override
    public void saveScheduledTransaction(ScheduledTransactionDto scheduledTransactionDto) {
           Transaction scheduledTransaction = Transaction.builder()
                    .transactionType(scheduledTransactionDto.getTransactionType())
                    .senderAccountNumber(scheduledTransactionDto.getSenderAccountNumber())
                    .receiverAccountNumber(scheduledTransactionDto.getReceiverAccountNumber())
                    .amount(scheduledTransactionDto.getAmount())
                    .isScheduled(true)
                    .status("PENDING")
                    .scheduleStatus(scheduledTransactionDto.getScheduleStatus())
                    .scheduledStartTime(scheduledTransactionDto.getScheduledStartTime())
                    .build();

           transactionRepository.save(scheduledTransaction);

           System.out.println("Scheduled Transaction saved successfully");

    }
}
