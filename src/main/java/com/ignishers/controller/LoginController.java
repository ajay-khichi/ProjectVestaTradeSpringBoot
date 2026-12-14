package com.ignishers.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.ignishers.daoimpl.CustomerDaoImpl;
import com.ignishers.daoimpl.StockDaoImpl;
import com.ignishers.daoimpl.UserDaoImpl;
import com.ignishers.enums.AccountStatus;
import com.ignishers.enums.Role;
import com.ignishers.pojo.Customer;
import com.ignishers.pojo.Stock;
import com.ignishers.pojo.User;
import com.ignishers.service.EmailService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @Autowired
    private UserDaoImpl userdao;

    @Autowired
    private CustomerDaoImpl cstdao;

    @Autowired
    private StockDaoImpl stockdao;

    @Autowired
    private EmailService emailService;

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

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/index";
    }

    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "OK";
    }

    @GetMapping({"/", "/index"})
    public String indexPage() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        addDemoHints(model);
        return "login";
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @GetMapping("/markets")
    public String marketPage() {
        return "markets";
    }

    @GetMapping("/about")
    public String aboutPage() {
        return "about";
    }

    @GetMapping("/pricing")
    public String pricingPage() {
        return "pricing";
    }

    @GetMapping("/contact")
    public String contactPage() {
        return "contact";
    }

    @PostMapping("/checkUser")
    public ModelAndView checkUserCredential(
            @RequestParam("email") String email,
            @RequestParam("password") String pass,
            HttpSession session) {

        User u = userdao.checkUserCred(email != null ? email.trim() : "", pass);
        if (u != null) {
            if (u.getRole() == Role.ADMIN) {
                session.setAttribute("user", u);
                session.setAttribute("welcome", "Welcome Admin");
                return new ModelAndView("redirect:/adminhome");
            }
            if (u.getRole() == Role.CUSTOMER) {
                if (u.getAccountStatus() == AccountStatus.VERIFIED) {
                    session.setAttribute("user", u);
                    session.setAttribute("welcome", "Welcome " + u.getFirstName());
                    emailService.sendMailLoginAlert(u);
                    return new ModelAndView("redirect:/customerhome");
                }
                ModelAndView mv = new ModelAndView("login");
                addDemoHints(mv);
                if (u.getAccountStatus() == AccountStatus.PENDING) {
                    mv.addObject("msg", "Your KYC verification is pending admin approval.");
                } else if (u.getAccountStatus() == AccountStatus.SUSPENDED) {
                    mv.addObject("msg", "Your account has been suspended by an administrator.");
                } else if (u.getAccountStatus() == AccountStatus.REJECTED) {
                    mv.addObject("msg", "Your account application was rejected.");
                }
                return mv;
            }
        }

        ModelAndView mv = new ModelAndView("login");
        addDemoHints(mv);
        mv.addObject("msg", "Invalid email or password. Please try again.");
        return mv;
    }

    @PostMapping("/register")
    public ModelAndView registerUser(Customer cst) {
        if (cstdao.addCustomer(cst)) {
            emailService.sendMailForRegister(cst);
            ModelAndView mv = new ModelAndView("login");
            addDemoHints(mv);
            mv.addObject("successMsg", "Registration successful! Please wait for admin KYC approval.");
            return mv;
        }
        return new ModelAndView("signup", "msg", "Registration failed — an account with this email, mobile, PAN, or Aadhaar may already exist.");
    }

    private void addDemoHints(Model model) {
        model.addAttribute("demoSeedEnabled", demoSeedEnabled);
        model.addAttribute("demoAdminEmail", demoAdminEmail);
        model.addAttribute("demoAdminPassword", demoAdminPassword);
        model.addAttribute("demoUserEmail", demoUserEmail);
        model.addAttribute("demoUserPassword", demoUserPassword);
    }

    private void addDemoHints(ModelAndView mv) {
        mv.addObject("demoSeedEnabled", demoSeedEnabled);
        mv.addObject("demoAdminEmail", demoAdminEmail);
        mv.addObject("demoAdminPassword", demoAdminPassword);
        mv.addObject("demoUserEmail", demoUserEmail);
        mv.addObject("demoUserPassword", demoUserPassword);
    }
}
