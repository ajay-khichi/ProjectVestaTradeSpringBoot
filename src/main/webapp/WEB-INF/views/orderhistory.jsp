<%@ page import="com.ignishers.pojo.Order"%>
<%@ page import="java.util.List"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Order History | VestaTrade</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"/>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"/>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@300;400;500;600;700&family=DM+Mono:wght@300;400;500&display=swap"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"/>
</head>
<body>

<%@include file="headeruser.jsp" %>

<div class="container py-4 py-md-5">
  <div class="d-flex justify-content-between align-items-center mb-4">
    <h4 class="fw-bold mb-0">Order History</h4>
    <a href="${pageContext.request.contextPath}/customerhome" class="btn-trade">+ New Trade</a>
  </div>

  <div class="tbl-wrap">
    <div class="table-responsive">
      <table class="table mb-0">
        <thead>
          <tr>
            <th>Order ID</th>
            <th>Stock</th>
            <th>Side</th>
            <th>Qty</th>
            <th>Price / Share</th>
            <th>Total Amount</th>
            <th>Executed At</th>
          </tr>
        </thead>
        <tbody>
        <%
          List<Order> orders = (List<Order>) request.getAttribute("orders");
          if (orders != null && !orders.isEmpty()) {
            for (Order order : orders) {
              boolean isBuy = "BUY".equals(order.getOrderType().name());
        %>
          <tr>
            <td class="vol-cell">#<%=order.getId()%></td>
            <td><span class="stk-sym"><%=order.getStockId()%></span></td>
            <td>
              <span class="badge <%= isBuy ? "bg-success-subtle text-success" : "bg-danger-subtle text-danger" %> mono px-2 py-1">
                <%=order.getOrderType()%>
              </span>
            </td>
            <td class="mono"><%=order.getQuantity()%></td>
            <td class="mono">₹<%=order.getPricePerShare()%></td>
            <td class="mono fw-semibold">₹<%=order.getTotalAmount()%></td>
            <td class="vol-cell"><%=order.getPlacedAt()%></td>
          </tr>
        <%
            }
          } else {
        %>
          <tr>
            <td colspan="7" class="text-center py-5 text-muted">
              <i class="bi bi-receipt fs-2 d-block mb-2"></i>
              No orders found yet. Visit <a href="${pageContext.request.contextPath}/customerhome" class="text-accent fw-bold">Markets</a> to place your first trade!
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
