
package com.virtutrade.dto;

import java.math.BigDecimal;

public class LoginResponse {

    private String message;
    private String token;
    private Long userId;
    private String fullName;
    private String email;
    private BigDecimal walletBalance;
    private String currency;

    public LoginResponse(String message, String token,
                         Long userId, String fullName,
                         String email, BigDecimal walletBalance,
                         String currency) {

        this.message = message;
        this.token = token;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.walletBalance = walletBalance;
        this.currency = currency;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getWalletBalance() {
        return walletBalance;
    }

    public String getCurrency() {
        return currency;
    }
}
