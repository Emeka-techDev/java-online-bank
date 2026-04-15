package com.emeka.java_online_bank.service.impl;

import com.emeka.java_online_bank.dto.Response.ScheduledTransactionDto;
import com.emeka.java_online_bank.dto.Response.TransactionDto;
import com.emeka.java_online_bank.entity.Transaction;

public interface TransactionService {
    void saveTransaction(TransactionDto transactionDto);

    void saveScheduledTransaction(ScheduledTransactionDto scheduledTransactionDto);
}
