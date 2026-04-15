package com.emeka.java_online_bank.utils;

import com.emeka.java_online_bank.dto.Response.BankResponse;
import com.emeka.java_online_bank.dto.Response.EmailDetails;
import com.emeka.java_online_bank.entity.ScheduleStatus;
import com.emeka.java_online_bank.entity.Transaction;
import com.emeka.java_online_bank.entity.User;
import com.emeka.java_online_bank.repository.TransactionRepository;
import com.emeka.java_online_bank.repository.UserRepository;
import com.emeka.java_online_bank.service.impl.EmailService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.swing.text.html.Option;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Component
@Transactional
public class ScheduledTransaction {
    @Autowired
    TransactionRepository transactionRepository;
    @Autowired
    UserRepository userRepository;


    @Autowired
    EmailService emailService;

    @Scheduled(fixedRate = 10000) // run every minute
    public void scheduleTask() {

        LocalDateTime now = LocalDateTime.now();

        List<Transaction> transactionList =
                transactionRepository.findByIsScheduledTrueAndScheduleStatus(ScheduleStatus.UNPAID)
                        .stream()
                        .filter(tx -> !tx.getScheduledStartTime().isAfter(LocalDateTime.now()))
                        .toList();


        transactionList.stream().forEach(transaction -> {
            try {
                // process transaction

                Optional<User> senderOpt = userRepository.findByAccountNumber(transaction.getSenderAccountNumber());
                Optional<User> receiverOpt = userRepository.findByAccountNumber(transaction.getReceiverAccountNumber());

                if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {

                    transaction.setScheduleStatus(ScheduleStatus.FAILED);

                    transaction.setStatus("FAILED");
                    transactionRepository.save(transaction);

                    // Send email to sender if sender exists
                    senderOpt.ifPresent(sender -> {
                        EmailDetails email = EmailDetails.builder()
                                .recipient(sender.getEmail())
                                .subject("Scheduled Transfer Failed")
                                .messageBody("Your scheduled transfer failed due to invalid account details.")
                                .build();

                        emailService.sendEmailAlert(email);
                    });

                    return; // skip this transaction and move to next
                }

                User sender = senderOpt.get();
                User receiver = receiverOpt.get();

                if (sender.getAccountBalance().compareTo(transaction.getAmount()) < 0) {
                    transaction.setScheduleStatus(ScheduleStatus.FAILED);
                    transaction.setStatus("FAILED");
                    transactionRepository.save(transaction);
                    EmailDetails senderEmailDetails = EmailDetails.builder()
                            .recipient(sender.getEmail())
                            .subject("Scheduled Transfer Failed")
                            .messageBody("Your Scheduled transfer of " + transaction.getAmount() + " to " + "\n" +
                                    sender.getFirstname() + " " + sender.getLastName() + "\n" +
                                    "Due to Insufficient Funds in your account "+ "\n " +
                                    "Recipient Account Name: "  + receiver.getFirstname() + " " + receiver.getLastName() + " " + receiver.getOtherName() + "\n" +
                                    "Account Number: " + receiver.getAccountNumber())
                            .build();

                    emailService.sendEmailAlert(senderEmailDetails);

                } else {
                    sender.setAccountBalance(sender.getAccountBalance().subtract(transaction.getAmount()));
                    userRepository.save(sender);
                    receiver.setAccountBalance(receiver.getAccountBalance().add(transaction.getAmount()));
                    userRepository.save(receiver);
                    transaction.setScheduleStatus(ScheduleStatus.PAID);
                    transaction.setStatus("SUCCESS");
                    transactionRepository.save(transaction);

                    EmailDetails senderEmailDetails = EmailDetails.builder()
                            .recipient(sender.getEmail())
                            .subject("Scheduled Transfer Successful")
                            .messageBody("You has successfully transferred " + transaction.getAmount() + " to " + "\n" +
                                    sender.getFirstname() + " " + sender.getLastName() + "\n" +
                                    "Your new Balance is : " + sender.getAccountBalance() + "\n " +
                                    "Recipient Account Name: "  + receiver.getFirstname() + " " + receiver.getLastName() + " " + receiver.getOtherName() + "\n" +
                                    "Account Number: " + sender.getAccountNumber())
                            .build();
                    emailService.sendEmailAlert(senderEmailDetails);

                    EmailDetails receiverEmailDetails = EmailDetails.builder()
                            .recipient(receiver.getEmail())
                            .subject("Scheduled Credit Alert")
                            .messageBody("You has successfully received " + transaction.getAmount() + " to " + "\n" +
                                    receiver.getFirstname() + " " + receiver.getLastName() + "\n" +
                                    "Your new Balance is : " + receiver.getAccountBalance() + "\n " +
                                    "Sender Account Name: "  + sender.getFirstname() + " " + sender.getLastName() + " " + sender.getOtherName() + "\n" +
                                    "Account Number: " + sender.getAccountNumber())
                            .build();

                    emailService.sendEmailAlert(receiverEmailDetails);
                }
            } catch (Exception e) {

                transaction.setScheduleStatus(ScheduleStatus.FAILED);
                transactionRepository.save(transaction);

                System.out.println("Error processing transaction: " + transaction.getTransactionId());
            }
        });
    }
}
