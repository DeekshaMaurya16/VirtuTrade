 
package com.virtutrade.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/watchlist")
@CrossOrigin(origins = "*")
public class WatchlistController {

    private final JdbcTemplate jdbcTemplate;

    public WatchlistController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Get all watchlist stocks
    @GetMapping
    public List<Map<String, Object>> getWatchlist() {

        String sql = """
            SELECT
                w.watchlist_id AS watchlistId,
                s.stock_id AS stockId,
                s.symbol AS symbol,
                s.company_name AS companyName,
                s.market AS market,
                s.currency AS currency,
                q.current_price AS currentPrice,
                q.price_change AS priceChange,
                q.change_percent AS changePercent
            FROM watchlist w
            JOIN stocks s ON w.stock_id = s.stock_id
            LEFT JOIN stock_quotes q ON s.stock_id = q.stock_id
            WHERE w.user_id = ?
            ORDER BY w.added_at DESC
            """;

        return jdbcTemplate.queryForList(sql, 1L);
    }

    // Add stock to watchlist
    @PostMapping("/add")
    public Map<String, Object> addToWatchlist(
            @RequestBody Map<String, Object> request) {

        Long stockId = Long.valueOf(
            request.get("stockId").toString()
        );

        Integer stockExists = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM stocks WHERE stock_id = ?",
            Integer.class,
            stockId
        );

        if (stockExists == null || stockExists == 0) {
            throw new IllegalArgumentException("Stock not found");
        }

        Integer alreadyExists = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM watchlist WHERE user_id = ? AND stock_id = ?",
            Integer.class,
            1L,
            stockId
        );

        if (alreadyExists != null && alreadyExists > 0) {
            return Map.of("message", "Stock already in watchlist");
        }

        jdbcTemplate.update(
            "INSERT INTO watchlist (user_id, stock_id) VALUES (?, ?)",
            1L,
            stockId
        );

        return Map.of("message", "Stock added to watchlist successfully");
    }

    // Remove stock from watchlist
    @DeleteMapping("/{stockId}")
    public Map<String, Object> removeFromWatchlist(
            @PathVariable Long stockId) {

        int deleted = jdbcTemplate.update(
            "DELETE FROM watchlist WHERE user_id = ? AND stock_id = ?",
            1L,
            stockId
        );

        if (deleted == 0) {
            return Map.of("message", "Stock not found in watchlist");
        }

        return Map.of("message", "Stock removed from watchlist");
    }
}
