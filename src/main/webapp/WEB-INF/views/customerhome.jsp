<%@page import="java.math.BigDecimal"%>
<%@page import="java.math.RoundingMode"%>
<%@page import="com.ignishers.pojo.Stock"%>
<%@page import="com.ignishers.pojo.Wallet"%>
<%@page import="java.util.List"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Markets | VestaTrade</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"/>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"/>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@300;400;500;600;700&family=DM+Mono:wght@300;400;500&display=swap"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"/>
</head>
<body>

<%@include file="headeruser.jsp" %>

<%
  List<Stock> lst = (List<Stock>) request.getAttribute("stocks");
  Wallet wallet = (Wallet) request.getAttribute("wallet");
  int totalStocks = (lst != null) ? lst.size() : 0;
%>

<div class="container py-4 py-md-5">

  <!-- QUICK SUMMARY BAR -->
  <div class="row g-3 mb-4">
    <div class="col-md-4">
      <div class="card card-sm d-flex flex-row align-items-center justify-content-between">
        <div>
          <div class="text-muted small mono">WALLET BALANCE</div>
          <div class="fs-4 fw-bold mono text-green">₹<%= wallet != null ? wallet.getBalance() : "0.00" %></div>
        </div>
        <a href="${pageContext.request.contextPath}/wallet" class="btn-trade">+ Add Funds</a>
      </div>
    </div>
    <div class="col-md-4">
      <div class="card card-sm d-flex flex-row align-items-center justify-content-between">
        <div>
          <div class="text-muted small mono">LISTED STOCKS</div>
          <div class="fs-4 fw-bold mono"><%=totalStocks%></div>
        </div>
        <span class="sector-tag">NSE LIVE</span>
      </div>
    </div>
    <div class="col-md-4">
      <div class="card card-sm d-flex flex-row align-items-center justify-content-between">
        <div>
          <div class="text-muted small mono">QUICK ACTIONS</div>
          <div class="small text-muted">Track returns &amp; orders</div>
        </div>
        <a href="${pageContext.request.contextPath}/portfolio" class="btn-trade">Portfolio &rarr;</a>
      </div>
    </div>
  </div>

  <!-- FILTERS -->
  <div class="filter-bar">
    <div class="row g-3 align-items-center">
      <div class="col-12 col-md-6">
        <div class="search-wrap">
          <i class="bi bi-search search-icon"></i>
          <input type="text" class="search-input" placeholder="Search by symbol or company name..." id="dbSearchInput" oninput="filterStockRows()">
        </div>
      </div>
      <div class="col-12 col-md-6 d-flex justify-content-md-end">
        <div class="tab-bar">
          <button type="button" class="tab-btn active" onclick="setDbFilter('all', this)">All</button>
          <button type="button" class="tab-btn" onclick="setDbFilter('up', this)">Gainers</button>
          <button type="button" class="tab-btn" onclick="setDbFilter('down', this)">Losers</button>
        </div>
      </div>
    </div>
  </div>

  <!-- TABLE -->
  <div class="tbl-wrap">
    <div class="table-responsive">
      <table class="table mb-0" id="stocksTable">
        <thead>
          <tr>
            <th>#</th>
            <th>Stock</th>
            <th>Current Price</th>
            <th>Prev Close</th>
            <th>Change</th>
            <th>Available Shares</th>
            <th class="text-end">Action</th>
          </tr>
        </thead>
        <tbody>
          <%
            if (lst != null && !lst.isEmpty()) {
              for (int i = 0; i < lst.size(); i++) {
                Stock stk = lst.get(i);
                BigDecimal curr = stk.getCurrentPrice();
                BigDecimal prev = stk.getPreviousClose() != null ? stk.getPreviousClose() : curr;
                BigDecimal diff = curr.subtract(prev);
                BigDecimal pct = BigDecimal.ZERO;
                if (prev.compareTo(BigDecimal.ZERO) > 0) {
                  pct = diff.divide(prev, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);
                }
                boolean isUp = diff.compareTo(BigDecimal.ZERO) >= 0;
          %>
          <tr data-search="<%= (stk.getSymbol() + " " + stk.getCompanyName()).toLowerCase() %>" data-dir="<%= isUp ? "up" : "down" %>">
            <td class="vol-cell"><%= i + 1 %></td>
            <td>
              <div class="stk-sym"><%= stk.getSymbol() %></div>
              <div class="stk-name"><%= stk.getCompanyName() %></div>
            </td>
            <td class="mono fw-semibold">₹<%= curr %></td>
            <td class="vol-cell">₹<%= prev %></td>
            <td>
              <span class="<%= isUp ? "chg-up" : "chg-dn" %>">
                <%= isUp ? "▲ +" : "▼ " %><%= pct %>%
              </span>
            </td>
            <td class="vol-cell"><%= stk.getAvailableShares() %></td>
            <td class="text-end">
              <a href="${pageContext.request.contextPath}/trading?symbol=<%=stk.getSymbol()%>" class="btn-trade">
                <i class="bi bi-graph-up me-1"></i>Trade &amp; Chart
              </a>
            </td>
          </tr>
          <%
              }
            } else {
          %>
          <tr>
            <td colspan="7" class="text-center py-4 text-muted">No stocks available right now.</td>
          </tr>
          <% } %>
        </tbody>
      </table>
    </div>
  </div>

  <div class="d-flex justify-content-between align-items-center mt-3 flex-wrap gap-2">
    <p class="text-muted mb-0" style="font-size:.82rem">Showing <span id="visibleCount"><%=totalStocks%></span> of <%=totalStocks%> stocks</p>
  </div>
</div>

<%@include file="footer.jsp" %>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/main.js"></script>
<script>
  let currentDirFilter = 'all';
  function setDbFilter(dir, btn) {
    currentDirFilter = dir;
    document.querySelectorAll('.tab-bar .tab-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    filterStockRows();
  }
  function filterStockRows() {
    const q = (document.getElementById('dbSearchInput').value || '').toLowerCase().trim();
    const rows = document.querySelectorAll('#stocksTable tbody tr[data-search]');
    let count = 0;
    rows.forEach(row => {
      const matchText = row.dataset.search.includes(q);
      const matchDir = currentDirFilter === 'all' || row.dataset.dir === currentDirFilter;
      const show = matchText && matchDir;
      row.style.display = show ? '' : 'none';
      if (show) count++;
    });
    document.getElementById('visibleCount').textContent = count;
  }
</script>
</body>
</html>
