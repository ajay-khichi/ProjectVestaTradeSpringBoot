<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/><meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Manage Customers | VestaTrade</title>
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
      <a href="${pageContext.request.contextPath}/verifypage" class="d-block h-100">
        <div class="card card-line">
          <div class="feat-icon green"><i class="bi bi-person-check"></i></div>
          <h5>KYC Account Verification</h5>
          <p class="mb-0">Approve, reject, or suspend pending customer registrations.</p>
        </div>
      </a>
    </div>
    <div class="col-md-5">
      <a href="${pageContext.request.contextPath}/getallcst" class="d-block h-100">
        <div class="card card-line">
          <div class="feat-icon teal"><i class="bi bi-people"></i></div>
          <h5>All Registered Users</h5>
          <p class="mb-0">View all traders and admins along with account statuses.</p>
        </div>
      </a>
    </div>
    <div class="col-md-5">
      <a href="${pageContext.request.contextPath}/amdcustomer" class="d-block h-100">
        <div class="card card-line">
          <div class="feat-icon orange"><i class="bi bi-person-gear"></i></div>
          <h5>Update / Delete / Block Customer</h5>
          <p class="mb-0">Modify bank details, reset credentials, or suspend accounts.</p>
        </div>
      </a>
    </div>
    <div class="col-md-5">
      <a href="${pageContext.request.contextPath}/getcustomer" class="d-block h-100">
        <div class="card card-line">
          <div class="feat-icon red"><i class="bi bi-search"></i></div>
          <h5>Find Customer by Email</h5>
          <p class="mb-0">Inspect a specific trader's KYC profile and bank information.</p>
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
