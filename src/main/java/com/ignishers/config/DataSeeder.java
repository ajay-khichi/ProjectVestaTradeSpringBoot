package com.ignishers.config;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.ignishers.enums.AccountStatus;
import com.ignishers.enums.Gender;
import com.ignishers.enums.Role;
import com.ignishers.pojo.Admin;
import com.ignishers.pojo.Customer;
import com.ignishers.pojo.Stock;
import com.ignishers.pojo.StockPriceHistory;
import com.ignishers.pojo.Wallet;
import com.ignishers.repository.AdminRepository;
import com.ignishers.repository.CustomerRepository;
import com.ignishers.repository.StockPriceHistoryRepository;
import com.ignishers.repository.StockRepository;
import com.ignishers.repository.UserRepository;
import com.ignishers.repository.WalletRepository;

/**
 * Seeds idempotent demo accounts, sample NSE stocks, and price history points
 * when app.demo.seed=true so recruiters and developers can test immediately.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Value("${app.demo.seed:true}")
    private boolean demoSeedEnabled;

    @Value("${app.demo.admin.email:admin@vestatrade.demo}")
    private String demoAdminEmail;

    @Value("${app.demo.admin.password:Admin@123}")
    private String demoAdminPassword;

    @Value("${app.demo.user.email:trader@vestatrade.demo}")
    private String demoUserEmail;

    @Value("${app.demo.user.password:Trader@123}")
    private String demoUserPassword;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private StockPriceHistoryRepository priceHistoryRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (!demoSeedEnabled) {
            return;
        }
        try {
            seedDemoAdmin();
            seedDemoCustomer();
            seedSampleStocks();
            seedMissingPriceHistory();
        } catch (Exception e) {
            log.warn("Demo seeding skipped due to error: {}", e.getMessage());
        }
    }

    private void seedDemoAdmin() {
        if (userRepository.findByEmail(demoAdminEmail).isPresent()) {
            return;
        }
        Admin admin = new Admin();
        admin.setFirstName("Demo");
        admin.setLastName("Admin");
        admin.setEmail(demoAdminEmail);
        admin.setPassword(demoAdminPassword);
        admin.setRole(Role.ADMIN);
        admin.setAccountStatus(AccountStatus.VERIFIED);
        admin.setEmployeeCode("EMP-DEMO-001");
        admin.setImgPath("defaultImage.png");
        adminRepository.save(admin);
        log.info("Seeded demo admin account: {}", demoAdminEmail);
    }

    private void seedDemoCustomer() {
        if (userRepository.findByEmail(demoUserEmail).isPresent()) {
            return;
        }
        Customer trader = new Customer();
        trader.setFirstName("Demo");
        trader.setLastName("Trader");
        trader.setEmail(demoUserEmail);
        trader.setPassword(demoUserPassword);
        trader.setRole(Role.CUSTOMER);
        trader.setAccountStatus(AccountStatus.VERIFIED);
        trader.setImgPath("defaultImage.png");
        trader.setMobile("9999900001");
        trader.setDateOfBirth(LocalDate.of(1998, 5, 15));
        trader.setGender(Gender.MALE);
        trader.setPan("DEMOT1234A");
        trader.setAadhar("1111 2222 3333");
        trader.setAddress("Demo Trading Desk, Indore, MP");
        trader.setBankAccount("1000200030004001");
        trader.setIfscCode("SBIN0001234");
        trader.setTermsAccepted(true);
        trader.setRiskDisclosure(true);

        Customer saved = customerRepository.save(trader);

        if (walletRepository.findByCustomerId(saved.getId()).isEmpty()) {
            Wallet wallet = new Wallet();
            wallet.setCustomerId(saved.getId());
            wallet.setBalance(new BigDecimal("100000.00"));
            walletRepository.save(wallet);
        }
        log.info("Seeded demo trader account: {} with ₹100,000.00 wallet balance", demoUserEmail);
    }

    private void seedSampleStocks() {
        if (stockRepository.count() > 0) {
            return;
        }
        List<Stock> defaults = List.of(
                new Stock("RELIANCE", "Reliance Industries Ltd", new BigDecimal("2948.10"), new BigDecimal("2887.30"), 5000L, true),
                new Stock("TCS", "Tata Consultancy Services", new BigDecimal("4125.35"), new BigDecimal("4091.75"), 4000L, true),
                new Stock("INFY", "Infosys Limited", new BigDecimal("1876.50"), new BigDecimal("1883.70"), 6000L, true),
                new Stock("HDFCBANK", "HDFC Bank Limited", new BigDecimal("1642.80"), new BigDecimal("1621.30"), 8000L, true),
                new Stock("ICICIBANK", "ICICI Bank Limited", new BigDecimal("1198.60"), new BigDecimal("1179.90"), 7500L, true),
                new Stock("TATAMOTORS", "Tata Motors Limited", new BigDecimal("968.40"), new BigDecimal("955.80"), 9000L, true),
                new Stock("SBIN", "State Bank of India", new BigDecimal("824.30"), new BigDecimal("819.10"), 10000L, true),
                new Stock("ITC", "ITC Limited", new BigDecimal("462.15"), new BigDecimal("460.85"), 12000L, true)
        );
        stockRepository.saveAll(defaults);
        log.info("Seeded {} sample NSE stocks", defaults.size());
    }

    private void seedMissingPriceHistory() {
        Iterable<Stock> stocks = stockRepository.findAll();
        java.util.List<StockPriceHistory> batch = new java.util.ArrayList<>();
        for (Stock stock : stocks) {
            if (priceHistoryRepository.countByStockSymbol(stock.getSymbol()) >= 2) {
                continue;
            }
            BigDecimal start = stock.getPreviousClose() != null ? stock.getPreviousClose() : stock.getCurrentPrice();
            BigDecimal end = stock.getCurrentPrice();
            if (start == null || end == null) {
                continue;
            }

            int points = 14;
            LocalDateTime now = LocalDateTime.now();
            Random rng = new Random(stock.getSymbol().hashCode());

            for (int i = 0; i < points; i++) {
                double t = (double) i / (points - 1);
                double base = start.doubleValue() + (end.doubleValue() - start.doubleValue()) * t;
                // Add subtle realistic intraday wave except on first and last point
                double jitter = (i == 0 || i == points - 1)
                        ? 0.0
                        : (rng.nextDouble() - 0.5) * 0.018 * base;
                BigDecimal pointPrice = BigDecimal.valueOf(Math.max(1.0, base + jitter))
                        .setScale(2, RoundingMode.HALF_UP);
                LocalDateTime ts = now.minusHours((long) (points - 1 - i) * 2);
                batch.add(new StockPriceHistory(stock.getSymbol(), pointPrice, ts));
            }
        }
        if (!batch.isEmpty()) {
            priceHistoryRepository.saveAll(batch);
        }
    }
}
