package com.ignishers.controller;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;

@Controller
@RequestMapping("/order")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    @Value("${app.razorpay.key-id:}")
    private String razorpayKeyId;

    @Value("${app.razorpay.secret:}")
    private String razorpaySecret;

    @PostMapping("/create")
    @ResponseBody
    public ResponseEntity<String> createOrder(@RequestParam("amount") String amountParam) {
        try {
            if (amountParam == null || amountParam.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Missing 'amount' parameter");
            }
            if (razorpayKeyId == null || razorpayKeyId.isBlank()
                    || razorpaySecret == null || razorpaySecret.isBlank()) {
                return ResponseEntity.status(503).body("Razorpay is not configured. Use Direct Demo Deposit or set RAZORPAY_KEY_ID & RAZORPAY_SECRET in .env.");
            }

            double parsed = Double.parseDouble(amountParam.trim());
            if (parsed <= 0) {
                return ResponseEntity.badRequest().body("Amount must be greater than zero");
            }
            int amountInPaise = (int) Math.round(parsed * 100);

            RazorpayClient razorpay = new RazorpayClient(razorpayKeyId.trim(), razorpaySecret.trim());

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "order_rcptid_" + System.currentTimeMillis());
            orderRequest.put("payment_capture", 1);

            Order order = razorpay.orders.create(orderRequest);
            return ResponseEntity.ok(order.toString());

        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body("Invalid amount format");
        } catch (Exception e) {
            log.error("Failed to create Razorpay order", e);
            return ResponseEntity.internalServerError().body("Unable to initialize payment gateway");
        }
    }
}
