package com.emeka.java_online_bank.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "data_bundle")
public class DataBundle {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String bundleId;
    private String name;
    private String network;
    private BigDecimal amount;
    private String duration;
}
