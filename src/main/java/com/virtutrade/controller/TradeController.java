
package com.virtutrade.controller;

import com.virtutrade.service.TradeService;

import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/trades")
@CrossOrigin(origins = "*")
public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @PostMapping("/buy")
    public Map<String, Object> buyStock(
            @RequestBody Map<String, Object> request) {

        Long stockId = Long.valueOf(
                request.get("stockId").toString()
        );

        BigDecimal quantity = new BigDecimal(
                request.get("quantity").toString()
        );

        return tradeService.buyStock(stockId, quantity);
    }
}
