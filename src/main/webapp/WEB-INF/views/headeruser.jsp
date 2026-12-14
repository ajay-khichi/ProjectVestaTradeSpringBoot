<%@page import="com.ignishers.pojo.User"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%
User isadmin = (User) session.getAttribute("user");
String ctxPath = request.getContextPath();
if (isadmin == null) {
    response.sendRedirect(ctxPath + "/login");
    return;
}
String reqUri = request.getRequestURI();
String userDp = (isadmin.getImgPath() != null && !isadmin.getImgPath().isBlank()) ? isadmin.getImgPath() : "defaultImage.png";
%>
<nav class="navbar navbar-expand-lg">
  <div class="container">
    <a class="navbar-brand" href="<%=ctxPath%>/customerhome">Vesta<span>Trade</span></a>

    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#nav">
      <i class="bi bi-list"></i>
    </button>

    <div class="collapse navbar-collapse" id="nav">
      <ul class="navbar-nav mx-auto gap-1">
        <li class="nav-item"><a class="nav-link <%= reqUri.contains("customerhome") || reqUri.contains("trading") ? "active" : "" %>" href="<%=ctxPath%>/customerhome">Markets</a></li>
        <li class="nav-item"><a class="nav-link <%= reqUri.contains("portfolio") ? "active" : "" %>" href="<%=ctxPath%>/portfolio">Portfolio</a></li>
        <li class="nav-item"><a class="nav-link <%= reqUri.contains("wallet") ? "active" : "" %>" href="<%=ctxPath%>/wallet">Wallet</a></li>
        <li class="nav-item"><a class="nav-link <%= reqUri.contains("orderhistory") ? "active" : "" %>" href="<%=ctxPath%>/orderhistory">Order History</a></li>
        <li class="nav-item"><a class="nav-link <%= reqUri.contains("editprofile") ? "active" : "" %>" href="<%=ctxPath%>/editprofile">Profile</a></li>
      </ul>

      <div class="d-flex align-items-center gap-3 ms-auto mt-2 mt-lg-0">
        <a href="<%=ctxPath%>/logout" class="nav-link btn-login"><i class="bi bi-box-arrow-right me-1"></i>Log Out</a>
        <img src="<%=ctxPath%>/dp/<%=userDp%>"
             alt="Profile"
             onerror="this.src='<%=ctxPath%>/dp/defaultImage.png'"
             style="width:40px;height:40px;border-radius:50%;object-fit:cover;border:2px solid var(--accent);">
      </div>
    </div>
  </div>
</nav>

<div class="page-header">
  <div class="container">
    <div class="row align-items-end g-3">
      <div class="col-lg-8">
        <h1>
          <%
            String msg = (String) session.getAttribute("welcome");
            out.print(msg != null ? msg : "Welcome Trader");
          %>
        </h1>
        <p class="mb-0">Live prices, interactive charts, and instant order execution for NSE &amp; BSE stocks</p>
      </div>
    </div>
  </div>
</div>
