<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Login | VestaTrade</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"/>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"/>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@300;400;500;600;700&family=DM+Mono:wght@300;400;500&display=swap"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"/>
</head>
<body>
<%@include file="header.jsp" %>
<div class="auth-wrap">

  <!-- LEFT PANEL -->
  <div class="auth-left">
    <div class="auth-left-bg"></div>
    <div class="auth-left-grid"></div>
    <a href="${pageContext.request.contextPath}/index" class="navbar-brand">Vesta<span>Trade</span></a>
    <div>
      <h2>Welcome Back, Trader.</h2>
      <p class="text-muted mb-4" style="font-size:.9rem">Sign in to access your portfolio, interactive stock charts, and instant order execution.</p>
      <div>
        <div class="auth-feature">
          <div class="af-icon" style="background:rgba(255,255,255,.15);color:#fff"><i class="bi bi-lightning-fill"></i></div>
          <div class="af-text"><strong>Instant Order Execution</strong><br>Real-time simulated NSE/BSE order placement</div>
        </div>
        <div class="auth-feature">
          <div class="af-icon" style="background:rgba(255,255,255,.15);color:#b8ffd6"><i class="bi bi-shield-check-fill"></i></div>
          <div class="af-text"><strong>KYC Verified Accounts</strong><br>Role-based trader &amp; admin access control</div>
        </div>
        <div class="auth-feature">
          <div class="af-icon" style="background:rgba(255,255,255,.15);color:#ffd8b0"><i class="bi bi-graph-up-arrow"></i></div>
          <div class="af-text"><strong>Live Price Charts &amp; P&amp;L</strong><br>Interactive stock graphs &amp; portfolio tracking</div>
        </div>
      </div>
    </div>
    <div class="auth-ticker">
      <div>NIFTY <span class="t-up">▲24,832</span></div>
      <div>SENSEX <span class="t-up">▲81,454</span></div>
      <div>USDINR <span class="t-up">▲83.42</span></div>
      <div>GOLD <span class="t-dn">▼72,450</span></div>
    </div>
  </div>

  <!-- RIGHT PANEL -->
  <div class="auth-right">
    <div class="auth-card">
      <h3>Sign In</h3>
      <p class="auth-sub">Enter your credentials to continue</p>

      <%
        String msg = (String) request.getAttribute("msg");
        String successMsg = (String) request.getAttribute("successMsg");
        if (msg != null && !msg.isBlank()) {
      %>
        <div class="err-banner">
          <i class="bi bi-exclamation-circle-fill"></i>
          <span><%=msg%></span>
        </div>
      <% } %>
      <% if (successMsg != null && !successMsg.isBlank()) { %>
        <div class="alert alert-success d-flex align-items-center gap-2 py-2" style="font-size:0.86rem;">
          <i class="bi bi-check-circle-fill"></i>
          <span><%=successMsg%></span>
        </div>
      <% } %>

      <form action="${pageContext.request.contextPath}/checkUser" method="post" id="loginForm">
        <div class="mb-3">
          <label class="form-label" for="loginEmail">Email *</label>
          <input type="email" id="loginEmail" name="email" class="form-control" placeholder="trader@vestatrade.demo" required/>
        </div>
        <div class="mb-3">
          <label class="form-label" for="loginPassword">Password *</label>
          <input type="password" id="loginPassword" name="password" class="form-control" placeholder="Enter your password" required/>
        </div>
        <button type="submit" class="btn-primary d-block w-100">
          Sign In <i class="bi bi-arrow-right ms-2"></i>
        </button>
      </form>

      <%
        Boolean demoEnabled = (Boolean) request.getAttribute("demoSeedEnabled");
        if (Boolean.TRUE.equals(demoEnabled)) {
          String dAdminEmail = (String) request.getAttribute("demoAdminEmail");
          String dAdminPass  = (String) request.getAttribute("demoAdminPassword");
          String dUserEmail  = (String) request.getAttribute("demoUserEmail");
          String dUserPass   = (String) request.getAttribute("demoUserPassword");
      %>
      <div class="mt-4 p-3 rounded-3 border" style="background:var(--card2);font-size:0.8rem;">
        <div class="d-flex align-items-center justify-content-between mb-2">
          <strong class="text-accent"><i class="bi bi-person-badge me-1"></i>Demo Accounts (Quick Fill)</strong>
          <span class="badge bg-primary-subtle text-primary mono">Sandbox</span>
        </div>
        <div class="d-flex gap-2">
          <button type="button" class="btn btn-sm btn-outline-primary flex-fill"
                  onclick="fillDemo('<%=dUserEmail%>', '<%=dUserPass%>')">
            <i class="bi bi-person me-1"></i>Test Trader
          </button>
          <button type="button" class="btn btn-sm btn-outline-dark flex-fill"
                  onclick="fillDemo('<%=dAdminEmail%>', '<%=dAdminPass%>')">
            <i class="bi bi-shield-lock me-1"></i>Test Admin
          </button>
        </div>
      </div>
      <% } %>

      <div class="sec-badge mt-4">
        <i class="bi bi-shield-check-fill"></i>
        256-bit encrypted &nbsp;&middot;&nbsp; SEBI registered &nbsp;&middot;&nbsp; CDSL &amp; NSDL DP
      </div>

      <p class="text-center text-muted mt-4" style="font-size:.85rem">
        Don't have an account? <a href="${pageContext.request.contextPath}/signup" class="text-accent fw-bold">Register now &rarr;</a>
      </p>
    </div>
  </div>

</div>
<%@include file="footer.jsp" %>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/main.js"></script>
<script>
  function fillDemo(email, pass) {
    document.getElementById('loginEmail').value = email;
    document.getElementById('loginPassword').value = pass;
  }
</script>
</body>
</html>
