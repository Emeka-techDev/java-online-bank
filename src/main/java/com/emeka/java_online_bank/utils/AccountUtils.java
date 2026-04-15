package com.emeka.java_online_bank.utils;

import java.time.Year;

public class AccountUtils {
    public static final String ACCOUNT_EXISTS_CODE = "001";
    public static final String ACCOUNT_EXISTS_MESSAGE = "This user already has an account";
    public static final String ACCOUNT_CREATION_SUCCESS_CODE = "002";
    public static final String ACCOUNT_CREATION_MESSAGE = "Account successfully created";
    public static final String ACCOUNT_NOT_EXIST_CODE = "003";
    public static final String ACCOUNT_NOT_EXIST_MESSAGE = "User with the provided Account Number does not exist";
    public static final String ACCOUNT_FOUND_CODE = "004";
    public static final String ACCOUNT_FOUND_SUCCESS = "User Account Found";
    public static final String ACCOUNT_CREDITED_SUCCESS_CODE = "005";
    public static final String ACCOUNT_CREDITED_SUCCESS_MESSAGE = "User Account Credited Succesfully";
    public static final String ACCOUNT_DEBITED_SUCCESS_CODE = "006";
    public static final String ACCOUNT_DEBITED_SUCCESS_MESSAGE = "User Account Debited Succesfully";
    public static final String INSUFFICIENT_FUNDS_CODE = "007";
    public static final String INSUFFICIENT_FUNDS_MESSAGE = "Insufficient funds";
    public static final String SOURCE_ACCOUNT_NOT_EXIST_CODE = "008";
    public static final String SOURCE_ACCOUNT_NOT_EXIST_MESSAGE = "The source account does not exist";
    public static final String SUCCESSFUL_TRANSFER_CODE = "009";
    public static final String SUCCESSFUL_TRANSFER_MESSAGE = "Transfer successful";
    public static final String SUCCESSFUL_SCHEDULED_TRANSFER_CODE = "010";
    public static final String SUCCESSFUL_SCHEDULED_TRANSFER_MESSAGE = "Scheduled Transfer successful";
    public static final String SUCCESSFUL_PREPAID_CODE = "011";

    public static final String SUCCESSFUL_ADD_BUNDLE_CODE = "012";
    public static final String SUCCESSFUL_ADD_BUNDLE_MESSAGE = "Bundles added successful";
    public static final String SUCCESSFUL_CHANGED_ACCOUNT_STATE_CODE = "013";
    public static final String SUCCESSFUL_CHANGED_ACCOUNT_STATE_MESSAGE = "UPDATED USER ACTIVE STATUS";

    public static String generateAccountNumber() {
       /**
        * currentyear, random 6 digits
        * */
       Year currentYear = Year.now();
       int min = 100000;
       int max = 999999;

       // generate a random number between min and max
       int randNumber = (int) Math.floor(Math.random() * (max - min + 1) + min);

       // convert the current and randomNumber to strings then concatenate them

       String year = String.valueOf(currentYear);

       String randomNumber = String.valueOf(randNumber);

       StringBuilder accountNumber = new StringBuilder();

       return accountNumber.append(year).append(year).append(randomNumber).toString();


    }
}
