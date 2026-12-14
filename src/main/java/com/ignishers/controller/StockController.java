package com.ignishers.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.ignishers.daoimpl.StockDaoImpl;
import com.ignishers.pojo.Stock;
import com.ignishers.pojo.StockPriceHistory;
import com.ignishers.repository.StockPriceHistoryRepository;

@Controller
public class StockController {

    @Autowired
    private StockDaoImpl stockdao;

    @Autowired
    private StockPriceHistoryRepository priceHistoryRepository;

    @GetMapping("/amdstock")
    public String amdstockpage() {
        return "amdstock";
    }

    @PostMapping("/amdstock")
    public ModelAndView amdstock(
            @RequestParam String symbol,
            @RequestParam(required = false, defaultValue = "") String companyName,
            @RequestParam(required = false, defaultValue = "0") double price,
            @RequestParam(required = false, defaultValue = "0") long shares,
            @RequestParam String action) {

        String cleanSymbol = symbol != null ? symbol.trim().toUpperCase() : "";
        if (cleanSymbol.isEmpty()) {
            return new ModelAndView("amdstock", "msg", "Stock symbol is required.");
        }

        Stock stock = stockdao.getStock(cleanSymbol);

        if ("Add".equals(action)) {
            if (price <= 0 || shares < 0 || companyName.isBlank()) {
                return new ModelAndView("amdstock", "msg", "Please enter valid company name, positive price, and shares.");
            }
            BigDecimal bdPrice = BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP);
            Stock s = new Stock();
            s.setSymbol(cleanSymbol);
            s.setCompanyName(companyName.trim());
            s.setCurrentPrice(bdPrice);
            s.setPreviousClose(bdPrice);
            s.setAvailableShares(shares);

            if (stockdao.addStock(s)) {
                priceHistoryRepository.save(new StockPriceHistory(cleanSymbol, bdPrice, LocalDateTime.now()));
                return new ModelAndView("amdstock", "msg", "Stock " + cleanSymbol + " added successfully.");
            }
            return new ModelAndView("amdstock", "msg", "Stock " + cleanSymbol + " already exists or could not be added.");
        }

        if ("Update".equals(action)) {
            if (stock != null) {
                if (price <= 0) {
                    return new ModelAndView("amdstock", "msg", "Price must be greater than zero.");
                }
                BigDecimal bdPrice = BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP);
                if (!companyName.isBlank()) {
                    stock.setCompanyName(companyName.trim());
                }
                stock.setPreviousClose(stock.getCurrentPrice());
                stock.setCurrentPrice(bdPrice);
                stock.setAvailableShares(shares);

                stockdao.updateStock(stock);
                priceHistoryRepository.save(new StockPriceHistory(cleanSymbol, bdPrice, LocalDateTime.now()));
                return new ModelAndView("amdstock", "msg", "Stock " + cleanSymbol + " updated successfully.");
            }
            return new ModelAndView("amdstock", "msg", "Stock not found: " + cleanSymbol);
        }

        if ("Delete".equals(action)) {
            if (stock != null && stockdao.deleteStock(stock)) {
                return new ModelAndView("amdstock", "msg", "Stock " + cleanSymbol + " deleted successfully.");
            }
            return new ModelAndView("amdstock", "msg", "Stock not found: " + cleanSymbol);
        }

        return new ModelAndView("amdstock");
    }

    @PostMapping("/getstockdetail")
    public ModelAndView getstock(@RequestParam String symbol) {
        Stock stock = stockdao.getStock(symbol != null ? symbol.trim().toUpperCase() : "");
        if (stock == null) {
            return new ModelAndView("getstock", "msg", "Stock not found.");
        }
        return new ModelAndView("getstk", "stk", stock);
    }

    @PostMapping("/updateStockPrice")
    public ModelAndView updateStockPrice(
            @RequestParam String symbol,
            @RequestParam BigDecimal newPrice,
            Model model) {

        ModelAndView mv = new ModelAndView("adminhome");
        Stock stk = stockdao.getStock(symbol);

        if (stk == null) {
            mv.addObject("msg1", "Stock not found: " + symbol);
        } else if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            mv.addObject("msg1", "New price must be greater than ₹0.");
        } else {
            BigDecimal scaledPrice = newPrice.setScale(2, RoundingMode.HALF_UP);
            stk.setPreviousClose(stk.getCurrentPrice());
            stk.setCurrentPrice(scaledPrice);
            if (stockdao.updateStock(stk)) {
                priceHistoryRepository.save(new StockPriceHistory(stk.getSymbol(), scaledPrice, LocalDateTime.now()));
                mv.addObject("msg1", "Price updated for " + stk.getSymbol() + " to ₹" + scaledPrice);
            } else {
                mv.addObject("msg1", "Stock price could not be updated.");
            }
        }
        mv.addObject("stocks", stockdao.getAllStocks());
        return mv;
    }
}
