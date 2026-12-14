package com.ignishers.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Properties;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.ignishers.pojo.FundTransaction;
import com.ignishers.pojo.Order;
import com.ignishers.pojo.User;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

/**
 * Asynchronous, fault-tolerant email notification service configured via .env / environment variables.
 * Uses Brevo HTTPS REST API (port 443) when BREVO_API_KEY is configured (works on Render Free Tier
 * where outbound SMTP ports are blocked), and falls back to standard SMTP for local development.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final URI BREVO_API_URI = URI.create("https://api.brevo.com/v3/smtp/email");

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${app.mail.enabled:true}")
    private boolean mailEnabled;

    @Value("${app.mail.brevo-api-key:}")
    private String rawBrevoApiKey;

    @Value("${app.mail.host:smtp.gmail.com}")
    private String smtpHost;

    @Value("${app.mail.port:587}")
    private String smtpPort;

    @Value("${app.mail.sender:}")
    private String rawSenderEmail;

    @Value("${app.mail.username:}")
    private String rawSmtpUsername;

    @Value("${app.mail.password:}")
    private String rawAppPassword;

    @Value("${app.mail.cc:}")
    private String rawCcEmail;

    private String clean(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if ((trimmed.startsWith("'") && trimmed.endsWith("'"))
                || (trimmed.startsWith("\"") && trimmed.endsWith("\""))) {
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        }
        return trimmed;
    }

    private void sendHtmlEmail(String toEmail, String subject, String htmlBody) {
        if (!mailEnabled) {
            log.debug("Email sending disabled (MAIL_ENABLED=false). Skipping '{}' to {}", subject, toEmail);
            return;
        }
        if (toEmail == null || toEmail.isBlank() || toEmail.endsWith(".demo")) {
            log.debug("Skipping email '{}' for demo/blank recipient: {}", subject, toEmail);
            return;
        }

        String sender = clean(rawSenderEmail);
        String cc = clean(rawCcEmail);
        String brevoApiKey = clean(rawBrevoApiKey);
        String wrappedHtml = wrapTemplate(subject, htmlBody);

        if (!brevoApiKey.isEmpty()) {
            sendViaBrevoApi(brevoApiKey, sender, toEmail, cc, subject, wrappedHtml);
            return;
        }

        sendViaSmtp(sender, toEmail, cc, subject, wrappedHtml);
    }

    private void sendViaBrevoApi(String apiKey, String sender, String toEmail, String cc,
                                 String subject, String htmlContent) {
        if (sender.isEmpty()) {
            log.warn("SENDER_EMAIL is missing. Cannot send '{}' via Brevo API.", subject);
            return;
        }
        try {
            JSONObject payload = new JSONObject();
            payload.put("sender", new JSONObject()
                    .put("name", "VestaTrade")
                    .put("email", sender));
            payload.put("to", new JSONArray()
                    .put(new JSONObject().put("email", toEmail)));
            if (!cc.isEmpty()) {
                payload.put("cc", new JSONArray()
                        .put(new JSONObject().put("email", cc)));
            }
            payload.put("subject", subject);
            payload.put("htmlContent", htmlContent);

            HttpRequest request = HttpRequest.newBuilder(BREVO_API_URI)
                    .timeout(Duration.ofSeconds(10))
                    .header("accept", "application/json")
                    .header("content-type", "application/json")
                    .header("api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                log.info("Sent email '{}' to {} via Brevo HTTPS API", subject, toEmail);
            } else {
                log.error("Brevo API failed ({}) for '{}' to {}: {}",
                        response.statusCode(), subject, toEmail, response.body());
            }
        } catch (Exception e) {
            log.error("Failed to send email '{}' to {} via Brevo API: {}", subject, toEmail, e.getMessage());
        }
    }

    private void sendViaSmtp(String sender, String toEmail, String cc, String subject, String htmlContent) {
        String smtpUser = clean(rawSmtpUsername);
        if (smtpUser.isEmpty()) {
            smtpUser = sender;
        }
        String password = clean(rawAppPassword);

        if (sender.isEmpty() || smtpUser.isEmpty() || password.isEmpty()) {
            log.warn("Email not configured (set BREVO_API_KEY or SMTP credentials). Skipping '{}' to {}",
                    subject, toEmail);
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", smtpPort);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");
        props.put("mail.smtp.writetimeout", "5000");

        final String authUser = smtpUser;
        final String authPass = password;
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(authUser, authPass);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(sender, "VestaTrade"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            if (!cc.isEmpty()) {
                message.setRecipients(Message.RecipientType.CC, InternetAddress.parse(cc));
            }
            message.setSubject(subject);
            message.setContent(htmlContent, "text/html; charset=UTF-8");
            Transport.send(message);
            log.info("Sent email '{}' to {} via SMTP", subject, toEmail);
        } catch (Exception e) {
            log.error("Failed to send email '{}' to {} via SMTP: {}", subject, toEmail, e.getMessage());
        }
    }

    private String wrapTemplate(String title, String content) {
        return "<div style='font-family:Arial,sans-serif;max-width:560px;margin:0 auto;border:1px solid #e5e7eb;border-radius:10px;overflow:hidden;'>"
                + "<div style='background:#0066cc;color:#ffffff;padding:18px 24px;'>"
                + "<h2 style='margin:0;font-size:20px;'>Vesta<span style='color:#93c5fd;'>Trade</span></h2>"
                + "<div style='font-size:12px;opacity:0.9;margin-top:2px;'>" + title + "</div>"
                + "</div>"
                + "<div style='padding:24px;color:#1f2937;line-height:1.6;font-size:14px;'>"
                + content
                + "<hr style='border:none;border-top:1px solid #e5e7eb;margin:24px 0;'/>"
                + "<p style='font-size:12px;color:#6b7280;margin:0;'>Team VestaTrade &middot; Secure Equity Trading Platform</p>"
                + "</div></div>";
    }

    @Async
    public void sendMailForRegister(User user) {
        String body = "<p>Dear <strong>" + user.getFirstName() + "</strong>,</p>"
                + "<p>Your VestaTrade account has been created successfully and is currently <strong>pending KYC approval</strong>.</p>"
                + "<p>Our verification team will review your details shortly and notify you via email.</p>";
        sendHtmlEmail(user.getEmail(), "Registration Initiated — VestaTrade", body);
    }

    @Async
    public void sendMailLoginAlert(User user) {
        String body = "<p>Dear <strong>" + user.getFirstName() + "</strong>,</p>"
                + "<p>A new sign-in to your VestaTrade account was detected.</p>"
                + "<p>If this was not you, please change your password immediately or contact VestaTrade Support.</p>";
        sendHtmlEmail(user.getEmail(), "Login Alert — VestaTrade", body);
    }

    @Async
    public void sendMailAfterVerify(User user) {
        String body = "<p>Dear <strong>" + user.getFirstName() + "</strong>,</p>"
                + "<p>Congratulations! Your KYC verification is complete and your account is now <strong>VERIFIED</strong>.</p>"
                + "<p>You can now sign in with your registered email (<strong>" + user.getEmail() + "</strong>) and start trading.</p>";
        sendHtmlEmail(user.getEmail(), "Account Verified — VestaTrade", body);
    }

    @Async
    public void sendMailAfterRejection(User user) {
        String body = "<p>Dear <strong>" + user.getFirstName() + "</strong>,</p>"
                + "<p>We regret to inform you that your account verification request was <strong>rejected</strong> due to a mismatch in the submitted KYC details.</p>"
                + "<p>Please contact support or re-apply with valid documentation.</p>";
        sendHtmlEmail(user.getEmail(), "Account Verification Rejected — VestaTrade", body);
    }

    @Async
    public void sendMailAfterSuspension(User user) {
        String body = "<p>Dear <strong>" + user.getFirstName() + "</strong>,</p>"
                + "<p>Your VestaTrade account has been <strong>suspended</strong> due to unusual activity.</p>"
                + "<p>Please reach out to VestaTrade Support for further assistance.</p>";
        sendHtmlEmail(user.getEmail(), "Security Alert: Account Suspended — VestaTrade", body);
    }

    @Async
    public void sendMailDeposit(User user, FundTransaction trans) {
        String body = "<p>Dear <strong>" + user.getFirstName() + "</strong>,</p>"
                + "<p>Your wallet has been credited successfully.</p>"
                + "<p><strong>Amount:</strong> &#8377;" + trans.getAmount() + "<br/>"
                + "<strong>Transaction ID:</strong> #" + trans.getId() + "<br/>"
                + "<strong>Date:</strong> " + trans.getCreatedAt() + "</p>";
        sendHtmlEmail(user.getEmail(), "Funds Credited to Wallet — VestaTrade", body);
    }

    @Async
    public void sendMailWithdraw(User user, FundTransaction trans) {
        String body = "<p>Dear <strong>" + user.getFirstName() + "</strong>,</p>"
                + "<p>A withdrawal from your VestaTrade wallet has been processed.</p>"
                + "<p><strong>Amount:</strong> &#8377;" + trans.getAmount() + "<br/>"
                + "<strong>Transaction ID:</strong> #" + trans.getId() + "<br/>"
                + "<strong>Date:</strong> " + trans.getCreatedAt() + "</p>";
        sendHtmlEmail(user.getEmail(), "Funds Debited from Wallet — VestaTrade", body);
    }

    @Async
    public void sendMailBuyStock(User user, Order order) {
        String body = "<p>Dear <strong>" + user.getFirstName() + "</strong>,</p>"
                + "<p>Your <strong>BUY</strong> order has been executed successfully.</p>"
                + "<p><strong>Symbol:</strong> " + order.getStockId() + "<br/>"
                + "<strong>Quantity:</strong> " + order.getQuantity() + "<br/>"
                + "<strong>Total Amount:</strong> &#8377;" + order.getTotalAmount() + "<br/>"
                + "<strong>Executed At:</strong> " + order.getPlacedAt() + "</p>";
        sendHtmlEmail(user.getEmail(), "Order Executed: Bought " + order.getStockId() + " — VestaTrade", body);
    }

    @Async
    public void sendMailSellStock(User user, Order order) {
        String body = "<p>Dear <strong>" + user.getFirstName() + "</strong>,</p>"
                + "<p>Your <strong>SELL</strong> order has been executed successfully.</p>"
                + "<p><strong>Symbol:</strong> " + order.getStockId() + "<br/>"
                + "<strong>Quantity:</strong> " + order.getQuantity() + "<br/>"
                + "<strong>Total Amount:</strong> &#8377;" + order.getTotalAmount() + "<br/>"
                + "<strong>Executed At:</strong> " + order.getPlacedAt() + "</p>";
        sendHtmlEmail(user.getEmail(), "Order Executed: Sold " + order.getStockId() + " — VestaTrade", body);
    }
}
