package com.virtutrade.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/portfolio")
@CrossOrigin(origins = "*")
public class PortfolioController {

    private final JdbcTemplate jdbcTemplate;

    public PortfolioController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<Map<String, Object>> getPortfolio() {

        String sql = """
            SELECT
                s.stock_id AS stockId,
                s.symbol AS symbol,
                s.company_name AS companyName,
                s.market AS market,
                s.currency AS currency,
                h.quantity AS quantity,
                h.average_buy_price AS averageBuyPrice,
                q.current_price AS currentPrice
            FROM holdings h
            JOIN stocks s
                ON h.stock_id = s.stock_id
            LEFT JOIN stock_quotes q
                ON s.stock_id = q.stock_id
            WHERE h.user_id = ?
            """;

        return jdbcTemplate.queryForList(sql, 1L);
    }
}
