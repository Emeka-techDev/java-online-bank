package com.emeka.java_online_bank.dto.Request;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BuyDataRequest {
     private String phoneNumber;
     private String network;
     private BigDecimal amount;
     private String duration;
     private String bundle_type;
}
