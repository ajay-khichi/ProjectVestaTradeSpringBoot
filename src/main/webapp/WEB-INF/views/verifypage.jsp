<%@page import="com.ignishers.enums.AccountStatus"%>
<%@page import="com.ignishers.pojo.Customer"%>
<%@page import="java.util.List" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>KYC Verification | VestaTrade</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" />
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" />
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@300;400;500;600;700&family=DM+Mono:wght@300;400;500&display=swap" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
</head>
<body>
<%@include file="headeradmin.jsp" %>

<div class="container py-4 py-md-5">
  <div class="d-flex justify-content-between align-items-center mb-4">
    <h4 class="fw-bold mb-0">Account KYC Verification Queue</h4>
    <a href="${pageContext.request.contextPath}/editcustomers" class="btn-outline btn-sm">
      <i class="bi bi-arrow-left me-1"></i>Customer Menu
    </a>
  </div>

  <%
    String msg2 = (String) request.getAttribute("msg2");
    if (msg2 != null && !msg2.isBlank()) {
  %>
    <div class="alert alert-info alert-dismissible fade show" role="alert">
      <i class="bi bi-info-circle-fill me-1"></i> <%=msg2%>
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
  <% } %>

  <div class="tbl-wrap">
    <div class="table-responsive">
      <table class="table mb-0">
        <thead>
          <tr>
            <th>Name</th>
            <th>Email</th>
            <th>PAN</th>
            <th>DOB</th>
            <th>Aadhaar</th>
            <th>Status</th>
            <th>Update Status</th>
          </tr>
        </thead>
        <tbody>
          <%
            List<Customer> cstList = (List<Customer>) request.getAttribute("unverifiedCustomers");
            if (cstList == null || cstList.isEmpty()) {
          %>
            <tr>
              <td colspan="7" class="text-center py-5 text-muted">
                <i class="bi bi-check2-circle fs-2 d-block mb-2 text-green"></i>
                All customer KYC requests are verified!
              </td>
            </tr>
          <%
            } else {
              for (Customer c : cstList) {
          %>
            <tr>
              <td class="fw-semibold"><%=c.getFirstName() + " " + c.getLastName()%></td>
              <td class="mono"><%=c.getEmail()%></td>
              <td class="mono"><%=c.getPan()%></td>
              <td class="vol-cell"><%=c.getDateOfBirth()%></td>
              <td class="mono"><%=c.getAadhar()%></td>
              <td><span class="badge bg-warning-subtle text-warning-emphasis mono"><%=c.getAccountStatus()%></span></td>
              <td>
                <form action="${pageContext.request.contextPath}/updateAccountStatus" method="post" class="d-flex gap-2 align-items-center">
                  <input type="hidden" name="email" value="<%=c.getEmail()%>" />
                  <select name="newStatus" class="form-select form-select-sm" style="min-width:130px;" required>
                    <option value="" disabled selected>Select Status</option>
                    <% for (AccountStatus status : AccountStatus.values()) { %>
                      <option value="<%=status.name()%>"><%=status.name()%></option>
                    <% } %>
                  </select>
                  <button type="submit" class="btn btn-primary btn-sm">Save</button>
                </form>
              </td>
            </tr>
          <% } } %>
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
