
package com.virtutrade.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final JdbcTemplate jdbcTemplate;

    public TransactionController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getTransactions() {

        String sql = """
            SELECT
                t.transaction_id AS transactionId,
                s.symbol AS symbol,
                s.company_name AS companyName,
                s.market AS market,
                t.transaction_type AS transactionType,
                t.quantity AS quantity,
                t.price AS price,
                t.currency AS currency,
                t.total_amount_inr AS totalAmountInr,
                t.transaction_time AS transactionTime
            FROM transactions t
            JOIN stocks s ON t.stock_id = s.stock_id
            WHERE t.user_id = ?
            ORDER BY t.transaction_time DESC
            """;

        return jdbcTemplate.queryForList(sql, 1L);
    }
}
