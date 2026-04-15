package com.emeka.java_online_bank.repository;

import com.emeka.java_online_bank.entity.DataBundle;
import com.emeka.java_online_bank.entity.Transaction;
import com.emeka.java_online_bank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.Optional;

public interface DataBundleRepository extends JpaRepository<DataBundle, String> {
    Optional<DataBundle> findByNetworkAndAmountAndDuration(
            String network,
            BigDecimal amount,
            String duration
    );
}
