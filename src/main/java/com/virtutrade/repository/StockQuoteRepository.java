 
package com.virtutrade.repository;

import com.virtutrade.entity.StockQuote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockQuoteRepository
        extends JpaRepository<StockQuote, Long> {
}
