package com.ignishers.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.ignishers.pojo.StockPriceHistory;

public interface StockPriceHistoryRepository extends CrudRepository<StockPriceHistory, Long> {

    List<StockPriceHistory> findByStockSymbolOrderByRecordedAtAsc(String stockSymbol);

    long countByStockSymbol(String stockSymbol);
}
