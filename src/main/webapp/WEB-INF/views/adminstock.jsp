<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Manage Stocks | VestaTrade</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"/>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"/>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@300;400;500;600;700&family=DM+Mono:wght@300;400;500&display=swap"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"/>
</head>
<body>

<%@include file="headeradmin.jsp" %>

<div class="container py-5">
  <div class="row g-4 justify-content-center">
    <div class="col-md-5">
      <a href="${pageContext.request.contextPath}/amdstock" class="d-block h-100">
        <div class="card card-line">
          <div class="feat-icon teal"><i class="bi bi-sliders"></i></div>
          <h5>Add / Update / Delete Stock</h5>
          <p class="mb-0">List new securities, update share pools and prices, or delist symbols.</p>
        </div>
      </a>
    </div>
    <div class="col-md-5">
      <a href="${pageContext.request.contextPath}/getstock" class="d-block h-100">
        <div class="card card-line">
          <div class="feat-icon green"><i class="bi bi-search"></i></div>
          <h5>Inspect Stock Details</h5>
          <p class="mb-0">Look up real-time pricing, previous close, and available shares by symbol.</p>
        </div>
      </a>
    </div>
  </div>
  <div class="text-center mt-4">
    <a href="${pageContext.request.contextPath}/adminhome" class="btn-outline">
      <i class="bi bi-arrow-left me-1"></i> Back to Dashboard
    </a>
  </div>
</div>

<%@include file="footer.jsp" %>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/main.js"></script>
</body>
</html>
