
package com.virtutrade.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "stock_quotes")
public class StockQuote {

    @Id
    @Column(name = "stock_id")
    private Long stockId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "stock_id")
    private Stock stock;

    @Column(name = "current_price")
    private BigDecimal currentPrice;

    @Column(name = "previous_close")
    private BigDecimal previousClose;

    @Column(name = "day_high")
    private BigDecimal dayHigh;

    @Column(name = "day_low")
    private BigDecimal dayLow;

    @Column(name = "price_change")
    private BigDecimal priceChange;

    @Column(name = "change_percent")
    private BigDecimal changePercent;

    public Long getStockId() {
        return stockId;
    }

    public Stock getStock() {
        return stock;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public BigDecimal getPreviousClose() {
        return previousClose;
    }

    public BigDecimal getDayHigh() {
        return dayHigh;
    }

    public BigDecimal getDayLow() {
        return dayLow;
    }

    public BigDecimal getPriceChange() {
        return priceChange;
    }

    public BigDecimal getChangePercent() {
        return changePercent;
    }
}
