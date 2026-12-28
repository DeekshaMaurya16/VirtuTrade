
package com.virtutrade.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@CrossOrigin(origins = "*")
public class WalletController {

    private final JdbcTemplate jdbcTemplate;

    public WalletController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public Map<String, Object> getWallet() {

        BigDecimal balance = jdbcTemplate.queryForObject(
            "SELECT balance FROM wallets WHERE user_id = ?",
            BigDecimal.class,
            1L
        );

        return Map.of("balance", balance);
    }
}
