package com.ignishers.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.ignishers.daoimpl.StockDaoImpl;
import com.ignishers.daoimpl.UserDaoImpl;
import com.ignishers.enums.AccountStatus;
import com.ignishers.pojo.Customer;
import com.ignishers.pojo.Stock;
import com.ignishers.pojo.User;
import com.ignishers.service.EmailService;

@Controller
public class AdminController {

    @Autowired
    private UserDaoImpl userdao;

    @Autowired
    private StockDaoImpl stockdao;

    @Autowired
    private EmailService emailService;

    @GetMapping("/adminhome")
    public String adminhomepage(Model model) {
        List<Stock> lst = stockdao.getAllStocks();
        model.addAttribute("stocks", lst);
        return "adminhome";
    }

    @GetMapping("/adminstock")
    public String adminstockpage() {
        return "adminstock";
    }

    @GetMapping("/editcustomers")
    public String editcustomerspage() {
        return "editcustomers";
    }

    @GetMapping("/amdcustomer")
    public String amdcustomerpage() {
        return "amdcustomer";
    }

    @GetMapping("/getcustomer")
    public String getcustomerpage() {
        return "getcustomer";
    }

    @GetMapping("/getstock")
    public String getstockpage() {
        return "getstock";
    }

    @GetMapping("/getallcst")
    public String getallcstpage(Model model) {
        List<User> lst = userdao.getAllUser();
        model.addAttribute("users", lst);
        return "getallcst";
    }

    @GetMapping("/verifypage")
    public String verifycustomerspage(Model model) {
        model.addAttribute("unverifiedCustomers", findUnverifiedCustomers());
        return "verifypage";
    }

    @PostMapping("/updateAccountStatus")
    public String updateAccountStatus(
            @RequestParam String email,
            @RequestParam String newStatus,
            Model model) {

        User existingUser = userdao.checkExistence(email);

        if (existingUser != null) {
            AccountStatus status = AccountStatus.valueOf(newStatus);
            existingUser.setAccountStatus(status);
            userdao.updateUser(existingUser);

            if (status == AccountStatus.VERIFIED) {
                emailService.sendMailAfterVerify(existingUser);
            } else if (status == AccountStatus.REJECTED) {
                emailService.sendMailAfterRejection(existingUser);
            } else if (status == AccountStatus.SUSPENDED) {
                emailService.sendMailAfterSuspension(existingUser);
            }
            model.addAttribute("msg2", "Account status updated to " + status + " for: " + email);
        } else {
            model.addAttribute("msg2", "User not found: " + email);
        }

        model.addAttribute("unverifiedCustomers", findUnverifiedCustomers());
        return "verifypage";
    }

    @PostMapping("/amdcst")
    public ModelAndView amdcst(
            @RequestParam String email,
            @RequestParam(required = false, defaultValue = "") String mobile,
            @RequestParam(required = false, defaultValue = "") String bankAccount,
            @RequestParam(required = false, defaultValue = "") String ifscCode,
            @RequestParam(required = false, defaultValue = "") String password,
            @RequestParam String b1) {

        User existingUser = userdao.checkExistence(email);

        if (existingUser == null || !(existingUser instanceof Customer)) {
            return new ModelAndView("amdcustomer", "msg", "No customer found with email: " + email);
        }

        Customer cst = (Customer) existingUser;

        if ("Update".equals(b1)) {
            if (!mobile.isBlank()) cst.setMobile(mobile);
            if (!bankAccount.isBlank()) cst.setBankAccount(bankAccount);
            if (!ifscCode.isBlank()) cst.setIfscCode(ifscCode);
            if (!password.isBlank()) cst.setPassword(password);
            if (userdao.updateUser(cst)) {
                return new ModelAndView("amdcustomer", "msg", "Customer updated successfully.");
            }
            return new ModelAndView("amdcustomer", "msg", "Customer could not be updated.");
        }
        if ("Delete".equals(b1)) {
            if (userdao.deleteUser(cst)) {
                return new ModelAndView("amdcustomer", "msg", "Customer deleted successfully.");
            }
            return new ModelAndView("amdcustomer", "msg", "Customer could not be deleted.");
        }
        if ("Block".equals(b1)) {
            cst.setAccountStatus(AccountStatus.SUSPENDED);
            if (userdao.updateUser(cst)) {
                emailService.sendMailAfterSuspension(cst);
                return new ModelAndView("amdcustomer", "msg", "Customer blocked successfully.");
            }
            return new ModelAndView("amdcustomer", "msg", "Customer could not be blocked.");
        }
        return new ModelAndView("amdcustomer", "msg", "Invalid action selected.");
    }

    @PostMapping("/getcst")
    public ModelAndView getcst(@RequestParam String email) {
        User user = userdao.checkExistence(email);
        if (user == null || !(user instanceof Customer)) {
            return new ModelAndView("getcustomer", "msg", "No customer found with email: " + email);
        }
        return new ModelAndView("getcst", "user", user);
    }

    private List<Customer> findUnverifiedCustomers() {
        List<User> lst = userdao.getAllUser();
        List<Customer> unverifiedCustomers = new ArrayList<>();
        if (lst != null) {
            for (User u : lst) {
                if (u instanceof Customer && u.getAccountStatus() != AccountStatus.VERIFIED) {
                    unverifiedCustomers.add((Customer) u);
                }
            }
        }
        return unverifiedCustomers;
    }
}
