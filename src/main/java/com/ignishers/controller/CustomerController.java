package com.ignishers.controller;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import com.ignishers.daoimpl.FundTransactionDaoImpl;
import com.ignishers.daoimpl.OrderDaoImpl;
import com.ignishers.daoimpl.StockDaoImpl;
import com.ignishers.daoimpl.UserDaoImpl;
import com.ignishers.enums.FundType;
import com.ignishers.enums.OrderType;
import com.ignishers.pojo.Customer;
import com.ignishers.pojo.FundTransaction;
import com.ignishers.pojo.Order;
import com.ignishers.pojo.PortfolioItem;
import com.ignishers.pojo.Stock;
import com.ignishers.pojo.StockPriceHistory;
import com.ignishers.pojo.User;
import com.ignishers.pojo.Wallet;
import com.ignishers.repository.StockPriceHistoryRepository;
import com.ignishers.repository.WalletRepository;
import com.ignishers.service.EmailService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class CustomerController {

    private static final DateTimeFormatter CHART_TIME_FMT = DateTimeFormatter.ofPattern("dd MMM HH:mm");

    @Autowired
    private UserDaoImpl userdao;

    @Autowired
    private StockDaoImpl stockdao;

    @Autowired
    private OrderDaoImpl orderDao;

    @Autowired
    private FundTransactionDaoImpl ftdao;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private StockPriceHistoryRepository priceHistoryRepository;

    @Autowired
    private EmailService emailService;

    @Value("${app.razorpay.key-id:}")
    private String razorpayKeyId;

    @GetMapping("/customerhome")
    public String customerhomepage(HttpSession session, Model model) {
        List<Stock> lst = stockdao.getAllStocks();
        model.addAttribute("stocks", lst);
        User u = (User) session.getAttribute("user");
        if (u instanceof Customer) {
            model.addAttribute("wallet", getOrCreateWallet(u.getId()));
        }
        return "customerhome";
    }

    @GetMapping("/orderhistory")
    public String orderHistoryPage(HttpSession session, Model model) {
        User u = (User) session.getAttribute("user");
        if (u instanceof Customer) {
            List<Order> orders = orderDao.getOrdersByCustomerId(u.getId());
            model.addAttribute("orders", orders);
        }
        return "orderhistory";
    }

    @GetMapping("/portfolio")
    public String portfoliopage(HttpSession session, Model model) {
        User u = (User) session.getAttribute("user");
        if (u instanceof Customer) {
            List<Order> orders = orderDao.getOrdersByCustomerId(u.getId());
            List<Stock> allStocks = stockdao.getAllStocks();
            Map<String, Stock> stockBySymbol = new HashMap<>();
            if (allStocks != null) {
                for (Stock s : allStocks) {
                    stockBySymbol.put(s.getSymbol(), s);
                }
            }
            Map<String, PortfolioItem> portfolioMap = new HashMap<>();

            if (orders != null) {
                for (Order o : orders) {
                    String symbol = o.getStockId();
                    PortfolioItem item = portfolioMap.getOrDefault(symbol, new PortfolioItem());
                    item.setStockSymbol(symbol);
                    Stock stk = stockBySymbol.get(symbol);
                    if (stk != null) {
                        item.setCompanyName(stk.getCompanyName());
                        item.setCurrentPrice(stk.getCurrentPrice());
                    } else {
                        item.setCompanyName(symbol);
                        item.setCurrentPrice(BigDecimal.ZERO);
                    }

                    if (o.getOrderType() == OrderType.BUY) {
                        int newQty = item.getQuantity() + o.getQuantity();
                        BigDecimal totalCost = item.getAveragePrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                        totalCost = totalCost.add(o.getTotalAmount());
                        if (newQty > 0) {
                            item.setAveragePrice(totalCost.divide(BigDecimal.valueOf(newQty), 2, RoundingMode.HALF_UP));
                        }
                        item.setQuantity(newQty);
                    } else if (o.getOrderType() == OrderType.SELL) {
                        item.setQuantity(item.getQuantity() - o.getQuantity());
                    }
                    portfolioMap.put(symbol, item);
                }
            }

            List<PortfolioItem> portfolio = new ArrayList<>();
            BigDecimal totalInvested = BigDecimal.ZERO;
            BigDecimal totalCurrentValue = BigDecimal.ZERO;

            for (PortfolioItem item : portfolioMap.values()) {
                if (item.getQuantity() > 0) {
                    BigDecimal totalValue = item.getCurrentPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    BigDecimal totalCost = item.getAveragePrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    BigDecimal profitLoss = totalValue.subtract(totalCost);
                    BigDecimal profitLossPercentage = BigDecimal.ZERO;
                    if (totalCost.compareTo(BigDecimal.ZERO) > 0) {
                        profitLossPercentage = profitLoss.divide(totalCost, 4, RoundingMode.HALF_UP)
                                .multiply(BigDecimal.valueOf(100))
                                .setScale(2, RoundingMode.HALF_UP);
                    }
                    item.setTotalValue(totalValue.setScale(2, RoundingMode.HALF_UP));
                    item.setProfitLoss(profitLoss.setScale(2, RoundingMode.HALF_UP));
                    item.setProfitLossPercentage(profitLossPercentage);
                    portfolio.add(item);

                    totalInvested = totalInvested.add(totalCost);
                    totalCurrentValue = totalCurrentValue.add(totalValue);
                }
            }

            BigDecimal totalPnL = totalCurrentValue.subtract(totalInvested).setScale(2, RoundingMode.HALF_UP);
            model.addAttribute("portfolio", portfolio);
            model.addAttribute("totalInvested", totalInvested.setScale(2, RoundingMode.HALF_UP));
            model.addAttribute("totalCurrentValue", totalCurrentValue.setScale(2, RoundingMode.HALF_UP));
            model.addAttribute("totalPnL", totalPnL);
        }
        return "portfolio";
    }

    @GetMapping("/wallet")
    public String walletpage(HttpSession session, Model model) {
        User u = (User) session.getAttribute("user");
        if (u instanceof Customer) {
            model.addAttribute("wallet", getOrCreateWallet(u.getId()));
        }
        model.addAttribute("razorpayKeyId", razorpayKeyId != null ? razorpayKeyId.trim() : "");
        return "wallet";
    }

    @RequestMapping(value = "/addFunds", method = {RequestMethod.GET, RequestMethod.POST})
    public ModelAndView addFunds(@RequestParam("amount") BigDecimal amount, HttpSession session) {
        User u = (User) session.getAttribute("user");
        if (!(u instanceof Customer)) {
            return new ModelAndView("redirect:/login");
        }
        Wallet w = getOrCreateWallet(u.getId());
        ModelAndView mv = new ModelAndView("wallet");
        mv.addObject("razorpayKeyId", razorpayKeyId != null ? razorpayKeyId.trim() : "");

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            mv.addObject("wallet", w);
            mv.addObject("errorMsg", "Please enter an amount greater than ₹0.");
            return mv;
        }

        w.setBalance(w.getBalance().add(amount));
        walletRepository.save(w);

        FundTransaction ft = new FundTransaction();
        ft.setWalletId(w.getId());
        ft.setFundType(FundType.DEPOSIT);
        ft.setAmount(amount);
        ftdao.addTransaction(ft);

        emailService.sendMailDeposit(u, ft);

        mv.addObject("wallet", w);
        mv.addObject("msg", "Successfully added ₹" + amount.setScale(2, RoundingMode.HALF_UP) + " to your wallet.");
        return mv;
    }

    @PostMapping("/withdrawFunds")
    public ModelAndView withdrawFunds(HttpSession session, @RequestParam BigDecimal amount) {
        User u = (User) session.getAttribute("user");
        if (!(u instanceof Customer)) {
            return new ModelAndView("redirect:/login");
        }
        Wallet w = getOrCreateWallet(u.getId());
        ModelAndView mv = new ModelAndView("wallet");
        mv.addObject("razorpayKeyId", razorpayKeyId != null ? razorpayKeyId.trim() : "");

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            mv.addObject("wallet", w);
            mv.addObject("errorMsg", "Please enter an amount greater than ₹0.");
            return mv;
        }
        if (w.getBalance().compareTo(amount) < 0) {
            mv.addObject("wallet", w);
            mv.addObject("errorMsg", "Insufficient balance! Available: ₹" + w.getBalance());
            return mv;
        }

        w.setBalance(w.getBalance().subtract(amount));
        walletRepository.save(w);

        FundTransaction ft = new FundTransaction();
        ft.setWalletId(w.getId());
        ft.setFundType(FundType.WITHDRAWAL);
        ft.setAmount(amount);
        ftdao.addTransaction(ft);

        emailService.sendMailWithdraw(u, ft);

        mv.addObject("wallet", w);
        mv.addObject("msg", "Successfully withdrew ₹" + amount.setScale(2, RoundingMode.HALF_UP) + " from your wallet.");
        return mv;
    }

    @GetMapping("/editprofile")
    public String editprofilepage(HttpSession session, Model model) {
        User u = (User) session.getAttribute("user");
        if (u != null) {
            model.addAttribute("cst", u);
        }
        return "editprofile";
    }

    @PostMapping("/updatePassword")
    public ModelAndView updatePassword(HttpSession session, @RequestParam("password") String password) {
        User u = (User) session.getAttribute("user");
        if (!(u instanceof Customer)) {
            return new ModelAndView("redirect:/login");
        }
        if (password == null || password.length() < 6) {
            return new ModelAndView("editprofile", "pwdError", "Password must be at least 6 characters.");
        }
        u.setPassword(password);
        userdao.updateUser(u);
        session.setAttribute("user", u);
        return new ModelAndView("editprofile", "pwdMsg", "Password updated successfully.");
    }

    @PostMapping("/updateDP")
    public ModelAndView updateDP(
            HttpSession session,
            @RequestParam("dp") MultipartFile file,
            HttpServletRequest request) throws IllegalStateException, IOException {

        User u = (User) session.getAttribute("user");
        if (!(u instanceof Customer)) {
            return new ModelAndView("redirect:/login");
        }
        if (file.isEmpty()) {
            return new ModelAndView("editprofile", "dpMsg", "Please select an image to upload.");
        }

        String originalName = file.getOriginalFilename();
        String safeFileName = (originalName != null ? new File(originalName).getName() : "profile.png")
                .replaceAll("[^a-zA-Z0-9._-]", "_");

        String uploadDir = request.getServletContext().getRealPath("/dp/");
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File target = new File(dir, safeFileName);
        file.transferTo(target);

        u.setImgPath(safeFileName);
        userdao.updateUser(u);
        session.setAttribute("user", u);
        return new ModelAndView("editprofile", "dpMsg", "Profile picture updated successfully.");
    }

    @RequestMapping(value = "/trading", method = {RequestMethod.GET, RequestMethod.POST})
    public ModelAndView tradingpage(@RequestParam String symbol, HttpSession session) {
        Stock stk = stockdao.getStock(symbol);
        return buildTradingView(stk, (User) session.getAttribute("user"), null, null, null, null);
    }

    @PostMapping("/processTrade")
    @Transactional
    public ModelAndView processTrade(
            @RequestParam String symbol,
            @RequestParam Integer quantity,
            @RequestParam String tradeType,
            HttpSession session) {

        User u = (User) session.getAttribute("user");
        if (!(u instanceof Customer)) {
            return new ModelAndView("redirect:/login");
        }

        Stock stk = stockdao.getStock(symbol);
        if (stk == null) {
            return buildTradingView(null, u, null, "Stock not found!", null, null);
        }
        if (quantity == null || quantity <= 0) {
            return buildTradingView(stk, u, null, "Quantity must be at least 1.", null, null);
        }

        OrderType type = OrderType.valueOf(tradeType);
        Wallet wallet = getOrCreateWallet(u.getId());
        int heldQuantity = getHeldQuantity(u.getId(), symbol);
        BigDecimal totalCost = stk.getCurrentPrice().multiply(BigDecimal.valueOf(quantity));

        if (type == OrderType.BUY) {
            if (wallet.getBalance().compareTo(totalCost) < 0) {
                return buildTradingView(stk, u, null,
                        "Insufficient wallet balance. You need ₹" + totalCost + " but have ₹" + wallet.getBalance(),
                        wallet, heldQuantity);
            }
            if (stk.getAvailableShares() < quantity) {
                return buildTradingView(stk, u, null,
                        "Not enough shares available in market. Available: " + stk.getAvailableShares(),
                        wallet, heldQuantity);
            }
            stk.setAvailableShares(stk.getAvailableShares() - quantity);
            stockdao.updateStock(stk);

            wallet.setBalance(wallet.getBalance().subtract(totalCost));
            walletRepository.save(wallet);
            heldQuantity += quantity;

        } else if (type == OrderType.SELL) {
            if (heldQuantity < quantity) {
                return buildTradingView(stk, u, null,
                        "You do not own enough shares to sell. Currently held: " + heldQuantity,
                        wallet, heldQuantity);
            }
            stk.setAvailableShares(stk.getAvailableShares() + quantity);
            stockdao.updateStock(stk);

            wallet.setBalance(wallet.getBalance().add(totalCost));
            walletRepository.save(wallet);
            heldQuantity -= quantity;
        }

        Order order = new Order();
        order.setCustomerId(u.getId());
        order.setStockId(stk.getSymbol());
        order.setOrderType(type);
        order.setQuantity(quantity);
        order.setPricePerShare(stk.getCurrentPrice());
        orderDao.addOrder(order);

        if (order.getOrderType() == OrderType.BUY) {
            emailService.sendMailBuyStock(u, order);
        } else {
            emailService.sendMailSellStock(u, order);
        }

        String actionWord = (type == OrderType.BUY) ? "Bought" : "Sold";
        return buildTradingView(stk, u,
                actionWord + " " + quantity + " share(s) of " + stk.getSymbol() + " for ₹" + totalCost + "!",
                null, wallet, heldQuantity);
    }

    private Wallet getOrCreateWallet(Long customerId) {
        Optional<Wallet> optWallet = walletRepository.findByCustomerId(customerId);
        return optWallet.orElseGet(() -> {
            Wallet newWallet = new Wallet();
            newWallet.setCustomerId(customerId);
            newWallet.setBalance(BigDecimal.ZERO);
            return walletRepository.save(newWallet);
        });
    }

    private int getHeldQuantity(Long customerId, String symbol) {
        List<Order> userOrders = orderDao.getOrdersByCustomerId(customerId);
        int heldQuantity = 0;
        if (userOrders != null) {
            for (Order o : userOrders) {
                if (symbol.equals(o.getStockId())) {
                    if (o.getOrderType() == OrderType.BUY) {
                        heldQuantity += o.getQuantity();
                    } else if (o.getOrderType() == OrderType.SELL) {
                        heldQuantity -= o.getQuantity();
                    }
                }
            }
        }
        return heldQuantity;
    }

    private ModelAndView buildTradingView(Stock stk, User u, String successMsg, String errorMsg,
                                          Wallet preloadedWallet, Integer preloadedHeldQty) {
        ModelAndView mv = new ModelAndView("trading");
        mv.addObject("stock", stk);
        if (successMsg != null) {
            mv.addObject("msg1", successMsg);
        }
        if (errorMsg != null) {
            mv.addObject("errorMsg", errorMsg);
        }
        if (u instanceof Customer) {
            mv.addObject("wallet", preloadedWallet != null ? preloadedWallet : getOrCreateWallet(u.getId()));
            if (stk != null) {
                mv.addObject("heldQuantity", preloadedHeldQty != null ? preloadedHeldQty : getHeldQuantity(u.getId(), stk.getSymbol()));
            }
        }
        if (stk != null) {
            List<StockPriceHistory> history = priceHistoryRepository
                    .findByStockSymbolOrderByRecordedAtAsc(stk.getSymbol());

            StringBuilder labels = new StringBuilder("[");
            StringBuilder prices = new StringBuilder("[");

            if (history != null && history.size() >= 2) {
                for (int i = 0; i < history.size(); i++) {
                    StockPriceHistory point = history.get(i);
                    if (i > 0) {
                        labels.append(",");
                        prices.append(",");
                    }
                    labels.append("\"").append(point.getRecordedAt().format(CHART_TIME_FMT)).append("\"");
                    prices.append(point.getPrice());
                }
            } else {
                labels.append("\"Prev Close\",\"Current\"");
                prices.append(stk.getPreviousClose() != null ? stk.getPreviousClose() : stk.getCurrentPrice())
                        .append(",")
                        .append(stk.getCurrentPrice());
            }
            labels.append("]");
            prices.append("]");

            mv.addObject("chartLabelsJson", labels.toString());
            mv.addObject("chartPricesJson", prices.toString());
        }
        return mv;
    }
}
