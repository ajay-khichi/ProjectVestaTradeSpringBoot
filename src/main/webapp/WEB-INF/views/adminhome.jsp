<%@page import="java.math.BigDecimal"%>
<%@page import="java.math.RoundingMode"%>
<%@page import="com.ignishers.pojo.Stock"%>
<%@page import="java.util.List"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Admin Dashboard | VestaTrade</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"/>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"/>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@300;400;500;600;700&family=DM+Mono:wght@300;400;500&display=swap"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"/>
</head>
<body>

<%@include file="headeradmin.jsp" %>

<%
  List<Stock> lst = (List<Stock>) request.getAttribute("stocks");
  int totalStocks = (lst != null) ? lst.size() : 0;
  String msg1 = (String) request.getAttribute("msg1");
%>

<div class="container py-4 py-md-5">

  <% if (msg1 != null && !msg1.isBlank()) { %>
    <div class="alert alert-info alert-dismissible fade show d-flex align-items-center gap-2 mb-4" role="alert">
      <i class="bi bi-info-circle-fill"></i>
      <span><%=msg1%></span>
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  <% } %>

  <!-- FILTERS -->
  <div class="filter-bar">
    <div class="row g-3 align-items-center">
      <div class="col-12 col-md-6">
        <div class="search-wrap">
          <i class="bi bi-search search-icon"></i>
          <input type="text" class="search-input" placeholder="Search listed stocks..." id="adminSearchInput" oninput="filterAdminStocks()">
        </div>
      </div>
      <div class="col-12 col-md-6 d-flex justify-content-md-end gap-2">
        <a href="${pageContext.request.contextPath}/amdstock" class="btn-primary btn-sm">
          <i class="bi bi-plus-lg me-1"></i>Manage Stocks
        </a>
        <a href="${pageContext.request.contextPath}/verifypage" class="btn-outline btn-sm">
          <i class="bi bi-person-check me-1"></i>KYC Verification
        </a>
      </div>
    </div>
  </div>

  <!-- TABLE -->
  <div class="tbl-wrap">
    <div class="table-responsive">
      <table class="table mb-0" id="adminStocksTable">
        <thead>
          <tr>
            <th>#</th>
            <th>Stock</th>
            <th>Current Price</th>
            <th>Prev Close</th>
            <th>Change</th>
            <th>Shares</th>
            <th>Update Live Price</th>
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
          <tr data-search="<%= (stk.getSymbol() + " " + stk.getCompanyName()).toLowerCase() %>">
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
            <td>
              <form action="${pageContext.request.contextPath}/updateStockPrice" method="post" class="d-flex align-items-center">
                <input type="hidden" name="symbol" value="<%=stk.getSymbol()%>"/>
                <div class="input-group input-group-sm" style="max-width: 210px;">
                  <span class="input-group-text">₹</span>
                  <input type="number" name="newPrice" class="form-control mono" step="0.01" min="0.01"
                         placeholder="<%=curr%>" aria-label="New price" required>
                  <button class="btn btn-primary" type="submit">Update</button>
                </div>
              </form>
            </td>
          </tr>
          <%
              }
            } else {
          %>
          <tr>
            <td colspan="7" class="text-center py-4 text-muted">No stocks found. Click "Manage Stocks" to add one.</td>
          </tr>
          <% } %>
        </tbody>
      </table>
    </div>
  </div>

  <div class="mt-3">
    <p class="text-muted mb-0" style="font-size:.82rem">Showing <span id="adminVisibleCount"><%=totalStocks%></span> of <%=totalStocks%> listed stocks</p>
  </div>
</div>

<%@include file="footer.jsp" %>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/main.js"></script>
<script>
  function filterAdminStocks() {
    const q = (document.getElementById('adminSearchInput').value || '').toLowerCase().trim();
    const rows = document.querySelectorAll('#adminStocksTable tbody tr[data-search]');
    let count = 0;
    rows.forEach(row => {
      const show = row.dataset.search.includes(q);
      row.style.display = show ? '' : 'none';
      if (show) count++;
    });
    document.getElementById('adminVisibleCount').textContent = count;
  }
</script>
</body>
</html>
