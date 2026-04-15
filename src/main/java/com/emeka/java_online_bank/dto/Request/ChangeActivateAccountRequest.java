package com.emeka.java_online_bank.dto.Request;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChangeActivateAccountRequest {
    private String accountNumber;
    private Boolean isActive;
}
