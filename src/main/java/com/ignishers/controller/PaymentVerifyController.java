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

import com.razorpay.Utils;

@Controller
@RequestMapping("/payment")
public class PaymentVerifyController {

    private static final Logger log = LoggerFactory.getLogger(PaymentVerifyController.class);

    @Value("${app.razorpay.secret:}")
    private String razorpaySecret;

    @PostMapping("/verify")
    @ResponseBody
    public ResponseEntity<String> verifyPayment(
            @RequestParam("razorpay_payment_id") String paymentId,
            @RequestParam("razorpay_order_id") String orderId,
            @RequestParam("razorpay_signature") String signature) {

        try {
            if (razorpaySecret == null || razorpaySecret.isBlank()) {
                return ResponseEntity.status(503).body("Payment gateway secret is not configured");
            }
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", orderId);
            options.put("razorpay_payment_id", paymentId);
            options.put("razorpay_signature", signature);

            boolean isValidSignature = Utils.verifyPaymentSignature(options, razorpaySecret.trim());

            if (isValidSignature) {
                return ResponseEntity.ok("Payment verified successfully!");
            } else {
                return ResponseEntity.badRequest().body("Payment verification failed!");
            }

        } catch (Exception e) {
            log.error("Error verifying Razorpay payment signature", e);
            return ResponseEntity.internalServerError().body("Unable to verify payment");
        }
    }
}
