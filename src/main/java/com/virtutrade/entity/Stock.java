
package com.virtutrade.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stocks")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stock_id")
    private Long stockId;

    private String symbol;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "exchange_name")
    private String exchangeName;

    private String market;

    private String currency;

    private String sector;

    @Column(name = "is_active")
    private Boolean isActive;

    public Long getStockId() {
        return stockId;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getExchangeName() {
        return exchangeName;
    }

    public String getMarket() {
        return market;
    }

    public String getCurrency() {
        return currency;
    }

    public String getSector() {
        return sector;
    }

    public Boolean getIsActive() {
        return isActive;
    }
}
