package com.emeka.java_online_bank.service.impl;

import com.emeka.java_online_bank.dto.Request.*;
import com.emeka.java_online_bank.dto.Response.BankResponse;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

public interface UserService {
    BankResponse createAccount(UserRequest userRequest);
    BankResponse login(LoginRequestDto request);

    BankResponse balanceEnquiry(EnquiryRequest enquiryRequest);

    String nameEnquiry(EnquiryRequest enquiryRequest);

    BankResponse creditAccount(CreditDebitRequest creditDebitRequest);

    BankResponse debitAccount(CreditDebitRequest creditDebitRequest);

    BankResponse transfer(TransferRequest request);

    BankResponse scheduleTransfer(ScheduleTransferRequest request, UserDetails userDetails);

    BankResponse airtimePurchase(BuyAirtimeRequest request, UserDetails userDetails);

    BankResponse dataPurchase(BuyDataRequest request, UserDetails userDetails);

    BankResponse payPrepaid(PayPrepaidRequest request, UserDetails userDetails);

    BankResponse addBundle(List<AddDataBundleRequest> request, UserDetails userDetails);

    BankResponse changeAccountActiveStatus(ChangeActivateAccountRequest request);
}
