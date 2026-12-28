 package com.virtutrade.repository;

import com.virtutrade.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StockRepository extends JpaRepository<Stock, Long> {

    List<Stock> findByIsActiveTrue();
}
