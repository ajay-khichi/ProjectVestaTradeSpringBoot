<%@ page import="java.math.BigDecimal"%>
<%@ page import="com.ignishers.pojo.PortfolioItem"%>
<%@ page import="java.util.List"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Portfolio | VestaTrade</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"/>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"/>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@300;400;500;600;700&family=DM+Mono:wght@300;400;500&display=swap"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"/>
</head>
<body>

<%@include file="headeruser.jsp" %>

<%
  List<PortfolioItem> portfolio = (List<PortfolioItem>) request.getAttribute("portfolio");
  BigDecimal totalInvested = (BigDecimal) request.getAttribute("totalInvested");
  BigDecimal totalCurrentValue = (BigDecimal) request.getAttribute("totalCurrentValue");
  BigDecimal totalPnL = (BigDecimal) request.getAttribute("totalPnL");
  if (totalInvested == null) totalInvested = BigDecimal.ZERO;
  if (totalCurrentValue == null) totalCurrentValue = BigDecimal.ZERO;
  if (totalPnL == null) totalPnL = BigDecimal.ZERO;
  boolean overallProfit = totalPnL.compareTo(BigDecimal.ZERO) >= 0;
%>

<div class="container py-4 py-md-5">

  <!-- KPI SUMMARY CARDS -->
  <div class="row g-3 mb-4">
    <div class="col-md-4">
      <div class="card card-sm">
        <div class="text-muted small mono">TOTAL INVESTED</div>
        <div class="fs-3 fw-bold mono mt-1">₹<%=totalInvested%></div>
      </div>
    </div>
    <div class="col-md-4">
      <div class="card card-sm">
        <div class="text-muted small mono">CURRENT VALUE</div>
        <div class="fs-3 fw-bold mono text-accent mt-1">₹<%=totalCurrentValue%></div>
      </div>
    </div>
    <div class="col-md-4">
      <div class="card card-sm">
        <div class="text-muted small mono">OVERALL P&amp;L</div>
        <div class="fs-3 fw-bold mono mt-1 <%= overallProfit ? "text-green" : "text-red" %>">
          <%= overallProfit ? "+" : "" %>₹<%=totalPnL%>
        </div>
      </div>
    </div>
  </div>

  <div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="fw-bold mb-0">Holdings</h4>
    <a href="${pageContext.request.contextPath}/customerhome" class="btn-trade">+ Buy More Stocks</a>
  </div>

  <div class="tbl-wrap">
    <div class="table-responsive">
      <table class="table mb-0">
        <thead>
          <tr>
            <th>Stock</th>
            <th>Qty</th>
            <th>Avg Buy Price</th>
            <th>LTP</th>
            <th>Current Value</th>
            <th>P&amp;L (%)</th>
            <th>P&amp;L (₹)</th>
            <th class="text-end">Action</th>
          </tr>
        </thead>
        <tbody>
        <%
          if (portfolio != null && !portfolio.isEmpty()) {
            for (PortfolioItem item : portfolio) {
              boolean isProfit = item.getProfitLoss().compareTo(BigDecimal.ZERO) >= 0;
              String colorClass = isProfit ? "chg-up" : "chg-dn";
              String plusSign = isProfit ? "+" : "";
        %>
          <tr>
            <td>
              <div class="stk-sym"><%=item.getStockSymbol()%></div>
              <div class="stk-name"><%=item.getCompanyName()%></div>
            </td>
            <td class="mono fw-semibold"><%=item.getQuantity()%></td>
            <td class="mono">₹<%=item.getAveragePrice()%></td>
            <td class="mono">₹<%=item.getCurrentPrice()%></td>
            <td class="mono fw-semibold">₹<%=item.getTotalValue()%></td>
            <td><span class="<%=colorClass%>"><%=plusSign%><%=item.getProfitLossPercentage()%>%</span></td>
            <td><span class="<%=colorClass%>"><%=plusSign%>₹<%=item.getProfitLoss()%></span></td>
            <td class="text-end">
              <a href="${pageContext.request.contextPath}/trading?symbol=<%=item.getStockSymbol()%>" class="btn-trade">Trade</a>
            </td>
          </tr>
        <%
            }
          } else {
        %>
          <tr>
            <td colspan="8" class="text-center py-5 text-muted">
              <i class="bi bi-briefcase fs-2 d-block mb-2"></i>
              No holdings yet. Visit <a href="${pageContext.request.contextPath}/customerhome" class="text-accent fw-bold">Markets</a> to start trading!
            </td>
          </tr>
        <% } %>
        </tbody>
      </table>
    </div>
  </div>
</div>

<%@include file="footer.jsp" %>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/main.js"></script>
</body>
</html>
