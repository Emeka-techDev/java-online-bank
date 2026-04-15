package com.emeka.java_online_bank.service.impl;

import com.emeka.java_online_bank.confg.JwtTokenProvider;
import com.emeka.java_online_bank.dto.Request.*;
import com.emeka.java_online_bank.dto.Response.*;
import com.emeka.java_online_bank.entity.*;
import com.emeka.java_online_bank.repository.DataBundleRepository;
import com.emeka.java_online_bank.repository.UserRepository;
import com.emeka.java_online_bank.utils.AccountUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static com.emeka.java_online_bank.utils.AccountUtils.generateAccountNumber;


@Service
@Slf4j
public class UserServiceImpl implements  UserService{
    @Autowired
    UserRepository userRepository;

    @Autowired
    EmailService emailService;

    @Autowired
    TransactionService transactionService;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JwtTokenProvider jwtTokenProvider;

    @Autowired
    DataBundleRepository dataBundleRepository;

    @Override
    public BankResponse createAccount(UserRequest userRequest) {

        if (userRepository.existsByEmail(userRequest.getEmail())) {
           return BankResponse.builder()
                   .responseCode(AccountUtils.ACCOUNT_EXISTS_CODE)
                   .responseMessage(AccountUtils.ACCOUNT_EXISTS_MESSAGE)
                   .accountInfo(null)
                   .build();

        }

        /**
         * Creating an account is saving a new user into the db
         */
        User user = User.builder()
                .firstname(userRequest.getFirstname())
                .lastName(userRequest.getLastName())
                .otherName(userRequest.getOtherName())
                .gender(userRequest.getGender())
                .address(userRequest.getAddress())
                .stateOfOrigin(userRequest.getStateOfOrigin())
                .accountNumber(generateAccountNumber())
                .accountBalance(BigDecimal.ZERO)
                .email(userRequest.getEmail())
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .role(Role.ROLE_USER)
                .phoneNumber(userRequest.getPhoneNumber())
                .alternativePhoneNumber(userRequest.getAlternativePhoneNumber())
                .status("ACTIVE")
                .build();

        User savedUser = userRepository.save(user);

        // Send email Alert
        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(savedUser.getEmail())
                .subject("ACCOUNT CREATION")
                .messageBody("Congratulations!!! Your Account has been successfully created \n" +
                        "Your Account Details: \n" +
                        "Account Name: " + savedUser.getFirstname() + " " + savedUser.getLastName() + " " + savedUser.getOtherName() + "\n" +
                        "Acccount Number: " + savedUser.getAccountNumber())

                .build();
        emailService.sendEmailAlert(emailDetails);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_CREATION_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_CREATION_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(savedUser.getAccountBalance())
                        .accountNumber(savedUser.getAccountNumber())
                        .accountName(savedUser.getFirstname() + " " + savedUser.getLastName() + " " + savedUser.getOtherName())
                        .build()
                ).build();
    }

    @Override
    public BankResponse balanceEnquiry(EnquiryRequest enquiryRequest) {
        boolean isAccountExist = userRepository.existsByAccountNumber(enquiryRequest.getAccountNumber());

        if (!isAccountExist) {
            return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_NOT_EXIST_CODE)
                .responseMessage(AccountUtils.ACCOUNT_NOT_EXIST_MESSAGE)
                .accountInfo(null)
                .build();
        }

        User foundUser = userRepository.findByAccountNumber(enquiryRequest.getAccountNumber()).orElseThrow(() -> new RuntimeException("User not found"));
        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_FOUND_CODE)
                .responseMessage(AccountUtils.ACCOUNT_FOUND_SUCCESS)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(foundUser.getAccountBalance())
                        .accountNumber(foundUser.getAccountNumber())
                        .accountName(foundUser.getFirstname() + " " + foundUser.getLastName() + " " + foundUser.getOtherName())
                        .build()
                )
                .build();
    }

    @Override
    public String nameEnquiry(EnquiryRequest enquiryRequest) {
        boolean isAccountExist = userRepository.existsByAccountNumber(enquiryRequest.getAccountNumber());

        if (!isAccountExist) {
            return AccountUtils.ACCOUNT_NOT_EXIST_MESSAGE;
        }

        User foundUser = userRepository.findByAccountNumber(enquiryRequest.getAccountNumber()).orElseThrow(() -> new RuntimeException("User not found"));
        return foundUser.getFirstname() + " " + foundUser.getLastName() + " " + foundUser.getOtherName();
    }

    @Override
    public BankResponse creditAccount(CreditDebitRequest request) {
        boolean isAccountExist = userRepository.existsByAccountNumber(request.getAccountNumber());

        if (!isAccountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        User userToCredit = userRepository.findByAccountNumber(request.getAccountNumber()).orElseThrow(() -> new RuntimeException("User not found"));
        userToCredit.setAccountBalance(userToCredit.getAccountBalance().add(request.getAmount()));
        userRepository.save(userToCredit);

        // Save Transaction
        TransactionDto transactionDto = TransactionDto.builder()
                .receiverAccountNumber(userToCredit.getAccountNumber())
                .transactionType("CREDIT")
                .amount(request.getAmount())
                .build();

        transactionService.saveTransaction(transactionDto);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_CREDITED_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_CREDITED_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(userToCredit.getAccountBalance())
                        .accountNumber(userToCredit.getAccountNumber())
                        .accountName(userToCredit.getFirstname() + " " + userToCredit.getLastName() + " " + userToCredit.getOtherName())
                        .build()
                )
                .build();
    }

    public BankResponse debitAccount(CreditDebitRequest request) {
        boolean isAccountExist = userRepository.existsByAccountNumber(request.getAccountNumber());

        if (!isAccountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        User userToDebit = userRepository.findByAccountNumber(request.getAccountNumber()).orElseThrow(() -> new RuntimeException("User not found"));

        if (userToDebit.getAccountBalance().compareTo(request.getAmount()) < 0) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_FUNDS_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_FUNDS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        userToDebit.setAccountBalance(userToDebit.getAccountBalance().subtract(request.getAmount()));
        userRepository.save(userToDebit);

        // Save Transaction
        TransactionDto transactionDto = TransactionDto.builder()
                .senderAccountNumber(userToDebit.getAccountNumber())
                .transactionType("DEBIT")
                .amount(request.getAmount())
                .build();

        transactionService.saveTransaction(transactionDto);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_DEBITED_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_DEBITED_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(userToDebit.getAccountBalance())
                        .accountNumber(userToDebit.getAccountNumber())
                        .accountName(userToDebit.getFirstname() + " " + userToDebit.getLastName() + " " + userToDebit.getOtherName())
                        .build()
                )
                .build();
    }

    @Override
    public BankResponse transfer(TransferRequest request) {
        // get the account to debit
        boolean debitAccountExist = userRepository.existsByAccountNumber(request.getSourceAccount());

        if (!debitAccountExist) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.SOURCE_ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccountUtils.SOURCE_ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        boolean creditAccount = userRepository.existsByAccountNumber(request.getDestinationAccount());

        User debitUser = userRepository.findByAccountNumber(request.getSourceAccount()).orElseThrow(() -> new RuntimeException("User not found"));

        if (debitUser.getAccountBalance().compareTo(request.getAmount()) < 0) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_FUNDS_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_FUNDS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        // check if the debit amount  is not more than the current account
        if (!creditAccount) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_NOT_EXIST_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_NOT_EXIST_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        // get account to credit

        User creditUser = userRepository.findByAccountNumber(request.getDestinationAccount()).orElseThrow(() -> new RuntimeException("User not found"));

        // debit the account
        debitUser.setAccountBalance(debitUser.getAccountBalance().subtract(request.getAmount()));
        userRepository.save(debitUser);

        // credit the other account
        creditUser.setAccountBalance(creditUser.getAccountBalance().add(request.getAmount()));
        userRepository.save(creditUser);


        EmailDetails senderEmailDetails = EmailDetails.builder()
                .recipient(debitUser.getEmail())
                .subject("Debit Alert")
                .messageBody("You has successfully transferred " + request.getAmount() + " to " + "\n" +
                        creditUser.getFirstname() + " " + creditUser.getLastName() + "\n" +
                        "Your new Balance is : " + debitUser.getAccountBalance() + "\n " +
                        "Recipient Account Name: "  + creditUser.getFirstname() + " " + creditUser.getLastName() + " " + creditUser.getOtherName() + "\n" +
                        "Account Number: " + creditUser.getAccountNumber())
                .build();
        emailService.sendEmailAlert(senderEmailDetails);

        EmailDetails receiverEmailDetails = EmailDetails.builder()
                .recipient(creditUser.getEmail())
                .subject("Credit Alert")
                .messageBody("You have received " + request.getAmount() + " from " + "\n" +
                        debitUser.getFirstname() + " " + debitUser.getLastName() + "\n" +
                        "Your new Balance is : " + creditUser.getAccountBalance() + "\n " +
                        "Sender Account Name: "  + debitUser.getFirstname() + " " + debitUser.getLastName() + " " + debitUser.getOtherName() + "\n" +
                        "Account Number: " + creditUser.getAccountNumber())
                .build();
        emailService.sendEmailAlert(receiverEmailDetails);

        // Save DEBIT userTransaction
        TransactionDto creditTransactionDto = TransactionDto.builder()
                .senderAccountNumber(debitUser.getAccountNumber())
                .receiverAccountNumber(creditUser.getAccountNumber())
                .transactionType("DEBIT")
                .amount(request.getAmount())
                .build();

        transactionService.saveTransaction(creditTransactionDto);

        // Save CREdit userTransaction
        TransactionDto creditTransactionDTO = TransactionDto.builder()
                .senderAccountNumber(debitUser.getAccountNumber())
                .receiverAccountNumber(creditUser.getAccountNumber())
                .transactionType("CREDIT")
                .amount(request.getAmount())
                .build();

        transactionService.saveTransaction(creditTransactionDTO);

        return BankResponse.builder()
                .responseCode(AccountUtils.SUCCESSFUL_TRANSFER_CODE)
                .responseMessage(AccountUtils.SUCCESSFUL_TRANSFER_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(debitUser.getAccountBalance())
                        .accountNumber(debitUser.getAccountNumber())
                        .accountName(debitUser.getFirstname() + " " + debitUser.getLastName() + " " + debitUser.getOtherName())
                        .build()
                )
                .build();

    }

    @Override
    public BankResponse scheduleTransfer(ScheduleTransferRequest request,  UserDetails userDetails) {

        // get authenticated user
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String username = authentication.getName();

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getAccountBalance().compareTo(request.getAmount()) < 0 ) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_FUNDS_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_FUNDS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        ScheduledTransactionDto scheduledTransactionDto = ScheduledTransactionDto.builder()
                .receiverAccountNumber(request.getReceiverAccountNumber())
                .senderAccountNumber(user.getAccountNumber())
                .amount(request.getAmount())
                .isScheduled(true)
                .scheduleStatus(ScheduleStatus.UNPAID)
                .transactionType("DEBIT")
                .scheduledStartTime(request.getScheduledStartTime())
                .build();
        transactionService.saveScheduledTransaction(scheduledTransactionDto);

        return BankResponse.builder()
                .responseCode(AccountUtils.SUCCESSFUL_SCHEDULED_TRANSFER_CODE)
                .responseMessage(AccountUtils.SUCCESSFUL_SCHEDULED_TRANSFER_MESSAGE)
                .build();
    }

    @Override
    public BankResponse airtimePurchase(BuyAirtimeRequest request, UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getAccountBalance().compareTo(request.getAmount()) < 0) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_FUNDS_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_FUNDS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        user.setAccountBalance(user.getAccountBalance().subtract(request.getAmount()));
        userRepository.save(user);

        // Save Transaction
        TransactionDto transactionDto = TransactionDto.builder()
                .senderAccountNumber(user.getAccountNumber())
                .transactionType("DEBIT")
                .amount(request.getAmount())
                .build();


        transactionService.saveTransaction(transactionDto);



        EmailDetails senderEmailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject(request.getNetwork())
                .messageBody("You has successfully Purchased ₦" + request.getAmount() + " " + request.getNetwork() + "airtime" + "\n" +

                        "Buy more airtime from your bank app and stand to get more amazing offer")
                .build();
        emailService.sendEmailAlert(senderEmailDetails);

        EmailDetails receiverEmailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("Debit Alert")
                .messageBody("Airtime purchase of : ₦" + request.getAmount() + "\n" +
                        "Your new Balance is : " + user.getAccountBalance() + "\n " +
                        "Sender Account Name: "  + user.getFirstname() + " " + user.getLastName() + " " + user.getOtherName() + "\n" +
                        "Account Number: " + user.getAccountNumber())
                .build();
        emailService.sendEmailAlert(receiverEmailDetails);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_DEBITED_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_DEBITED_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(user.getAccountBalance())
                        .accountNumber(user.getAccountNumber())
                        .accountName(user.getFirstname() + " " + user.getLastName() + " " + user.getOtherName())
                        .build()
                )
                .build();
    }

    @Override
    public BankResponse dataPurchase(BuyDataRequest request, UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getAccountBalance().compareTo(request.getAmount()) < 0) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_FUNDS_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_FUNDS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }


        DataBundle dataBundle = dataBundleRepository.findByNetworkAndAmountAndDuration(
                        request.getNetwork(),
                        request.getAmount(),
                        request.getDuration()
                )
                .orElseThrow(() -> new RuntimeException("Package does not exist"));

        user.setAccountBalance(user.getAccountBalance().subtract(request.getAmount()));
        userRepository.save(user);

        // Save Transaction
        TransactionDto transactionDto = TransactionDto.builder()
                .senderAccountNumber(user.getAccountNumber())
                .transactionType("DEBIT")
                .amount(request.getAmount())
                .build();

        transactionService.saveTransaction(transactionDto);

        EmailDetails senderEmailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject(request.getNetwork())
                .messageBody("You has successfully Purchased " + dataBundle.getName() + " of " + dataBundle.getNetwork()   + " data which expires in " + dataBundle.getDuration() +  "\n" +
                        "Buy more data from your bank app and stand to get more amazing offer")
                .build();
        emailService.sendEmailAlert(senderEmailDetails);

        EmailDetails receiverEmailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("Debit Alert")
                .messageBody("Data purchase of : ₦" + request.getAmount() + "\n" +
                        "Your new Balance is : " + user.getAccountBalance() + "\n " +
                        "Sender Account Name: "  + user.getFirstname() + " " + user.getLastName() + " " + user.getOtherName() + "\n" +
                        "Account Number: " + user.getAccountNumber())
                .build();
        emailService.sendEmailAlert(receiverEmailDetails);

        return BankResponse.builder()
                .responseCode(AccountUtils.ACCOUNT_DEBITED_SUCCESS_CODE)
                .responseMessage(AccountUtils.ACCOUNT_DEBITED_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(user.getAccountBalance())
                        .accountNumber(user.getAccountNumber())
                        .accountName(user.getFirstname() + " " + user.getLastName() + " " + user.getOtherName())
                        .build()
                )
                .build();
    }

    @Override
    public BankResponse payPrepaid(PayPrepaidRequest request, UserDetails userDetails) {
       // 1 unit = 500Naira;
        BigDecimal perUnit = BigDecimal.valueOf(500.00);
        BigDecimal units = request.getAmount()
                .divide(perUnit, 2, RoundingMode.HALF_UP);
        String prepaidNumber =  generateAccountNumber();

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getAccountBalance().compareTo(request.getAmount()) < 0 ) {
            return BankResponse.builder()
                    .responseCode(AccountUtils.INSUFFICIENT_FUNDS_CODE)
                    .responseMessage(AccountUtils.INSUFFICIENT_FUNDS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        // debit the account
        user.setAccountBalance(user.getAccountBalance().subtract(request.getAmount()));
        userRepository.save(user);

        EmailDetails senderEmailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("Prepaid Purchase")
                .messageBody("You has successfully bought prepaid meter of " + request.getAmount()  + "\n" +
                         "Which is worth: " + units + " units" + "\n" +
                        "Let there be light \uD83D\uDCA1")
                .build();
        emailService.sendEmailAlert(senderEmailDetails);

        EmailDetails receiverEmailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("Debit Alert")
                .messageBody("Prepaid purchase of : " + request.getAmount() + "\n" +
                        "Your new Balance is : " + user.getAccountBalance() + "\n " +
                        "Sender Account Name: "  + user.getFirstname() + " " + user.getLastName() + " " + user.getOtherName() + "\n" +
                        "Account Number: " + user.getAccountNumber())
                .build();
        emailService.sendEmailAlert(receiverEmailDetails);

        // Save DEBIT userTransaction
        TransactionDto creditTransactionDto = TransactionDto.builder()
                .senderAccountNumber(user.getAccountNumber())
                .transactionType("DEBIT")
                .amount(request.getAmount())
                .build();

        transactionService.saveTransaction(creditTransactionDto);


        return BankResponse.builder()
                .responseCode(AccountUtils.SUCCESSFUL_PREPAID_CODE)
                .responseMessage(prepaidNumber)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(user.getAccountBalance())
                        .accountNumber(user.getAccountNumber())
                        .accountName(user.getFirstname() + " " + user.getLastName() + " " + user.getOtherName())
                        .build()
                )
                .build();
    }

    @Override
    public BankResponse addBundle(List<AddDataBundleRequest> request, UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        request.stream().forEach(addDataBundleRequest -> {
              DataBundle dataBundle = DataBundle.builder()
                    .amount(addDataBundleRequest.getAmount())
                    .name(addDataBundleRequest.getName())
                    .network(addDataBundleRequest.getNetwork())
                    .duration(addDataBundleRequest.getDuration())
                    .build();

              dataBundleRepository.save(dataBundle);
        });

        return BankResponse.builder()
                .responseCode(AccountUtils.SUCCESSFUL_ADD_BUNDLE_CODE)
                .responseMessage(AccountUtils.SUCCESSFUL_ADD_BUNDLE_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(user.getAccountBalance())
                        .accountNumber(user.getAccountNumber())
                        .accountName(user.getFirstname() + " " + user.getLastName() + " " + user.getOtherName())
                        .build()
                )
                .build();
    }

    @Override
    public BankResponse changeAccountActiveStatus(ChangeActivateAccountRequest request) {
        try {
            User user = userRepository.findByAccountNumber(request.getAccountNumber())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            user.setIsActive(request.getIsActive());
            userRepository.save(user);

            return BankResponse.builder()
                    .responseCode(AccountUtils.SUCCESSFUL_CHANGED_ACCOUNT_STATE_CODE)
                    .responseMessage(AccountUtils.SUCCESSFUL_CHANGED_ACCOUNT_STATE_MESSAGE)
                    .accountInfo(AccountInfo.builder()
                            .accountBalance(user.getAccountBalance())
                            .accountNumber(user.getAccountNumber())
                            .accountName(user.getFirstname() + " " + user.getLastName() + " " + user.getOtherName())
                            .build()
                    )
                    .build();
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public BankResponse login(LoginRequestDto loginDto) {
        Authentication authentication = null;
        authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword())
        );
        try {
            EmailDetails loginAlert = EmailDetails.builder()
                    .subject("You're logged in")
                    .recipient(loginDto.getEmail())
                    .messageBody("You logged into yoru account. If you did not initiate this please contact your bank")
                    .build();

            emailService.sendEmailAlert(loginAlert);
        } catch (Exception e) {
            log.warn("Email failed but login continues");
        }

        return BankResponse.builder()
                .responseCode("200")
                .responseMessage(jwtTokenProvider.generateToken(authentication))
                .build();
    }
}
