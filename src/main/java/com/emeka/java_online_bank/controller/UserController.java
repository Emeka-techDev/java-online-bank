package com.emeka.java_online_bank.controller;

import com.emeka.java_online_bank.dto.Request.*;
import com.emeka.java_online_bank.dto.Response.BankResponse;
import com.emeka.java_online_bank.service.impl.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@Tag(name = "User Account Management APIs")
public class UserController {
    @Autowired
    UserService userService;

    @Operation(
            summary = "Create New User Account",
            description = "Creating a new user and assigning an account ID"
    )
    @ApiResponse(
          responseCode = "201",
          description = "Http Status 201 CREATED"
    )

    @PostMapping("/signup")
    public BankResponse createAccount(@RequestBody UserRequest userRequest) {
        return userService.createAccount(userRequest);
    }

    @PostMapping("/login")
    public BankResponse login(@RequestBody LoginRequestDto request) {
        return userService.login(request);
    }

    @Operation(
            summary = "Balance Enquiry",
            description = "Retrieve user's balance given account number"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 SUCCESS"
    )

    @GetMapping("/balance-enquiry")
    public BankResponse balanceEnquiry(@RequestBody EnquiryRequest request) {
        return userService.balanceEnquiry(request);
    }

    @Operation(
            summary = "Name Enquiry",
            description = "Retrieve user's name given account number"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Http Status 200 SUCCESS"
    )
    @GetMapping("name-enquiry")
    public String nameEnquiry(@RequestBody EnquiryRequest request) {
        return userService.nameEnquiry(request);
    }

    @PostMapping("credit-account")
    @PreAuthorize("hasAuthority('ADMIN')")
    public BankResponse creditAccount(@RequestBody CreditDebitRequest request) {
        return userService.creditAccount(request);
    }
    @PostMapping("debit-account")
    @PreAuthorize("hasAuthority('ADMIN')")
    public BankResponse debitAccount(@RequestBody CreditDebitRequest request) {
        return userService.debitAccount(request);
    }

    @PostMapping("deactivate-account")
    @PreAuthorize("hasAuthority('ADMIN')")
    public BankResponse deactiveAccount(@RequestBody ChangeActivateAccountRequest request) {
        return userService.changeAccountActiveStatus(request);
    }

    @GetMapping("get-all-users")
    @PreAuthorize("hasAuthority('ADMIN')")
    public BankResponse users(@RequestBody ChangeActivateAccountRequest request) {
        return userService.changeAccountActiveStatus(request);
    }

    @PostMapping("transfer")
    public BankResponse transfer(@RequestBody TransferRequest request) {
        return userService.transfer(request);
    }

    @PostMapping("schedule-transfer")
    public BankResponse scheduleTransfer(@RequestBody ScheduleTransferRequest request
    , @AuthenticationPrincipal UserDetails userDetails) {
        return userService.scheduleTransfer(request, userDetails);
    }

    @PostMapping("buy-airtime")
    public BankResponse buyAirtime(@RequestBody BuyAirtimeRequest request,
                                   @AuthenticationPrincipal UserDetails userDetails) {
        return userService.airtimePurchase(request, userDetails);
    }

//    @PostMapping("buy-data")
//    public BankResponse buyData(@RequestBody BuyDataRequest request
//    , @AuthenticationPrincipal UserDetails userDetails) {
//        return userService.dataPurchase(request, userDetails);
//    }

    @PostMapping("pay-prepaid")
    public BankResponse payPrepaid(@RequestBody PayPrepaidRequest request
    , @AuthenticationPrincipal UserDetails userDetails) {
        return userService.payPrepaid(request, userDetails);
    }

    @PostMapping("add-bundle")
    public BankResponse addBundle(@RequestBody List<AddDataBundleRequest> request,
                                  @AuthenticationPrincipal UserDetails userDetails) {
        return userService.addBundle(request, userDetails);
    }



//    @PostMapping("generate-bank-statement")
//    public generateBankState() {
//        generateStatement
//    }
}
