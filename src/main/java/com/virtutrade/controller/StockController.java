
package com.virtutrade.controller;

import com.virtutrade.entity.Stock;
import com.virtutrade.entity.StockQuote;
import com.virtutrade.repository.StockRepository;
import com.virtutrade.repository.StockQuoteRepository;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "*")
public class StockController {

    private final StockRepository stockRepository;
    private final StockQuoteRepository quoteRepository;

    public StockController(
            StockRepository stockRepository,
            StockQuoteRepository quoteRepository) {
        this.stockRepository = stockRepository;
        this.quoteRepository = quoteRepository;
    }

    @GetMapping
    public List<Map<String, Object>> getAllStocks() {

        List<Stock> stocks = stockRepository.findByIsActiveTrue();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Stock stock : stocks) {

            Map<String, Object> data = new HashMap<>();

            data.put("stockId", stock.getStockId());
            data.put("symbol", stock.getSymbol());
            data.put("companyName", stock.getCompanyName());
            data.put("market", stock.getMarket());
            data.put("exchangeName", stock.getExchangeName());
            data.put("currency", stock.getCurrency());
            data.put("sector", stock.getSector());

            Optional<StockQuote> quote =
                    quoteRepository.findById(stock.getStockId());

            if (quote.isPresent()) {
                StockQuote q = quote.get();

                data.put("currentPrice", q.getCurrentPrice());
                data.put("priceChange", q.getPriceChange());
                data.put("changePercent", q.getChangePercent());
            } else {
                data.put("currentPrice", null);
                data.put("priceChange", null);
                data.put("changePercent", null);
            }

            result.add(data);
        }

        return result;
    }
}
