
package com.virtutrade.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
public class TradeService {

    private final JdbcTemplate jdbcTemplate;

    private static final Long USER_ID = 1L;

    // Demo conversion rate: 1 USD = 85 INR
    private static final BigDecimal USD_RATE =
            new BigDecimal("85.00");

    public TradeService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public Map<String, Object> buyStock(
            Long stockId, BigDecimal quantity) {

        if (stockId == null || quantity == null ||
                quantity.compareTo(BigDecimal.ZERO) <= 0 ||
                quantity.stripTrailingZeros().scale() > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter a valid stock and whole-number quantity."
            );
        }

        // Get stock and current price
        Map<String, Object> stock;

        try {
            stock = jdbcTemplate.queryForMap(
                "SELECT s.stock_id, s.symbol, s.currency, " +
                "q.current_price " +
                "FROM stocks s " +
                "JOIN stock_quotes q ON s.stock_id = q.stock_id " +
                "WHERE s.stock_id = ? AND s.is_active = 1",
                stockId
            );
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Stock or its price was not found."
            );
        }

        String symbol = (String) stock.get("symbol");
        String currency = (String) stock.get("currency");

        BigDecimal price = (BigDecimal) stock.get("current_price");

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock price is unavailable."
            );
        }

        // Convert US stock price into INR
        BigDecimal exchangeRate =
                "USD".equals(currency)
                ? USD_RATE
                : BigDecimal.ONE;

        BigDecimal totalAmount = price
                .multiply(quantity)
                .multiply(exchangeRate)
                .setScale(2, RoundingMode.HALF_UP);

        // Lock wallet while processing purchase
        BigDecimal walletBalance;

        try {
            walletBalance = jdbcTemplate.queryForObject(
                    "SELECT balance FROM wallets " +
                    "WHERE user_id = ? FOR UPDATE",
                    BigDecimal.class,
                    USER_ID
            );
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Wallet not found."
            );
        }

        if (walletBalance.compareTo(totalAmount) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient wallet balance."
            );
        }

        // Deduct money from wallet
        BigDecimal remainingBalance =
                walletBalance.subtract(totalAmount);

        jdbcTemplate.update(
                "UPDATE wallets SET balance = ? WHERE user_id = ?",
                remainingBalance,
                USER_ID
        );

        // Add stock to holdings or update existing holding
        jdbcTemplate.update(
            "INSERT INTO holdings " +
            "(user_id, stock_id, quantity, average_buy_price) " +
            "VALUES (?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE " +
            "average_buy_price = " +
            "((quantity * average_buy_price) + " +
            "(VALUES(quantity) * VALUES(average_buy_price))) " +
            "/ (quantity + VALUES(quantity)), " +
            "quantity = quantity + VALUES(quantity)",
            USER_ID,
            stockId,
            quantity,
            price
        );

        // Save transaction history
        jdbcTemplate.update(
            "INSERT INTO transactions " +
            "(user_id, stock_id, transaction_type, quantity, " +
            "price, currency, exchange_rate, total_amount_inr) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            USER_ID,
            stockId,
            "BUY",
            quantity,
            price,
            currency,
            exchangeRate,
            totalAmount
        );

        return Map.of(
                "message", "Stock purchased successfully!",
                "symbol", symbol,
                "quantity", quantity,
                "price", price,
                "currency", currency,
                "exchangeRate", exchangeRate,
                "totalAmountInr", totalAmount,
                "remainingBalance", remainingBalance
        );
    }
}
