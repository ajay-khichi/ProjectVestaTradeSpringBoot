<%@ page import="com.ignishers.pojo.Wallet"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Wallet | VestaTrade</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"/>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"/>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@300;400;500;600;700&family=DM+Mono:wght@300;400;500&display=swap"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"/>
  <script src="https://checkout.razorpay.com/v1/checkout.js" defer></script>
</head>
<body>

<%@include file="headeruser.jsp" %>

<%
  String msg1 = (String) request.getAttribute("msg");
  String errorMsg = (String) request.getAttribute("errorMsg");
  Wallet w = (Wallet) request.getAttribute("wallet");
  String rzpKey = (String) request.getAttribute("razorpayKeyId");
  boolean hasRazorpay = (rzpKey != null && !rzpKey.isBlank());
%>

<div class="container py-5">
  <div class="row justify-content-center">
    <div class="col-md-7 col-lg-6">
      <div class="card text-center p-4 p-md-5">
        <span class="section-tag mb-2">TRADING WALLET</span>

        <% if (msg1 != null) { %>
          <div class="alert alert-success alert-dismissible fade show text-start" role="alert">
            <i class="bi bi-check-circle-fill me-1"></i> <%=msg1%>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
          </div>
        <% } %>
        <% if (errorMsg != null) { %>
          <div class="alert alert-danger alert-dismissible fade show text-start" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-1"></i> <%=errorMsg%>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
          </div>
        <% } %>

        <% if (w != null) { %>
          <h1 class="display-4 fw-bold mono text-green mb-1">₹<%=w.getBalance()%></h1>
          <p class="text-muted mb-4">Available Margin &amp; Trading Balance</p>

          <!-- Quick amount chips -->
          <div class="d-flex justify-content-center gap-2 mb-3 flex-wrap">
            <button type="button" class="btn-trade" onclick="setAddAmount(1000)">+₹1,000</button>
            <button type="button" class="btn-trade" onclick="setAddAmount(5000)">+₹5,000</button>
            <button type="button" class="btn-trade" onclick="setAddAmount(25000)">+₹25,000</button>
          </div>

          <form action="${pageContext.request.contextPath}/addFunds" id="paymentForm" method="post" class="mt-2">
            <label class="form-label text-start">Deposit Funds</label>
            <div class="input-group mb-3">
              <span class="input-group-text">₹</span>
              <input type="number" class="form-control form-control-lg mono" name="amount" id="amount"
                     placeholder="Enter deposit amount" min="1" step="0.01" required>
              <button class="btn btn-primary fw-semibold" type="submit">
                <%= hasRazorpay ? "Pay via Razorpay" : "Add Demo Funds" %>
              </button>
            </div>
          </form>

          <form action="${pageContext.request.contextPath}/withdrawFunds" method="post" class="mt-4">
            <label class="form-label text-start">Withdraw Funds</label>
            <div class="input-group mb-2">
              <span class="input-group-text">₹</span>
              <input type="number" class="form-control form-control-lg mono" name="amount"
                     placeholder="Enter withdrawal amount" min="1" step="0.01" required>
              <button class="btn btn-outline-danger fw-semibold" type="submit">Withdraw</button>
            </div>
          </form>

          <div class="sec-badge mt-4">
            <i class="bi bi-shield-check-fill"></i>
            <%= hasRazorpay ? "Secured by Razorpay Checkout" : "Sandbox Mode — Instant Demo Deposits Enabled" %>
          </div>
        <% } else { %>
          <div class="alert alert-danger">Unable to load wallet details. Please sign in again.</div>
        <% } %>
      </div>
    </div>
  </div>
</div>

<%@include file="footer.jsp" %>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/main.js"></script>
<script>
  function setAddAmount(val) {
    document.getElementById('amount').value = val;
  }

  const razorpayKey = "<%= hasRazorpay ? rzpKey : "" %>";
  if (razorpayKey) {
    document.getElementById("paymentForm").addEventListener("submit", function (e) {
      e.preventDefault();
      const amount = document.getElementById("amount").value;

      fetch("${pageContext.request.contextPath}/order/create", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: "amount=" + encodeURIComponent(amount)
      })
      .then(res => {
        if (!res.ok) throw new Error("Payment gateway unavailable");
        return res.json();
      })
      .then(order => {
        const options = {
          key: razorpayKey,
          amount: order.amount,
          currency: "INR",
          name: "VestaTrade Pvt. Ltd.",
          order_id: order.id,
          handler: function () {
            window.location = "${pageContext.request.contextPath}/addFunds?amount=" + encodeURIComponent(amount);
          }
        };
        const rzp1 = new Razorpay(options);
        rzp1.open();
      })
      .catch(() => {
        // Fallback to direct deposit if Razorpay order creation fails in sandbox
        e.target.submit();
      });
    });
  }
</script>
</body>
</html>
