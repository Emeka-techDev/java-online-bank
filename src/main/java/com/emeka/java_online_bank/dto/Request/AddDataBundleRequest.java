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
public class AddDataBundleRequest {
    private String name;
    private String network;
    private BigDecimal amount;
    private String duration;
}
