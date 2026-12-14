<%@page import="com.ignishers.enums.Role"%>
<%@page import="com.ignishers.pojo.User"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Error ${statusCode != null ? statusCode : 500} | VestaTrade</title>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"/>
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"/>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Space+Grotesk:wght@400;500;600;700&family=DM+Mono:wght@400;500&display=swap"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"/>
</head>
<body>
<%
  User currentUser = (User) session.getAttribute("user");
  String ctx = request.getContextPath();
  String homeUrl = ctx + "/index";
  String homeLabel = "Back to Home";
  if (currentUser != null) {
      if (currentUser.getRole() == Role.ADMIN) {
          homeUrl = ctx + "/adminhome";
          homeLabel = "Back to Admin Dashboard";
      } else {
          homeUrl = ctx + "/customerhome";
          homeLabel = "Back to Dashboard";
      }
  }
  Object codeObj = request.getAttribute("statusCode");
  int code = (codeObj != null) ? Integer.parseInt(codeObj.toString()) : 500;
  String title = (String) request.getAttribute("errorTitle");
  if (title == null) title = "Something Went Wrong";
  String message = (String) request.getAttribute("errorMessage");
  if (message == null) message = "An unexpected error occurred. Please try again.";
%>

<nav class="navbar navbar-expand-lg">
  <div class="container">
    <a class="navbar-brand" href="<%=homeUrl%>">Vesta<span>Trade</span></a>
  </div>
</nav>

<main class="container py-5">
  <div class="row justify-content-center">
    <div class="col-md-7 col-lg-5">
      <div class="card text-center p-4 p-md-5 mt-4">
        <div class="mx-auto mb-3 d-flex align-items-center justify-content-center rounded-circle"
             style="width:72px;height:72px;background:<%= code == 404 ? "#e6f0ff" : "#fdecea" %>;color:<%= code == 404 ? "#0066cc" : "#c0392b" %>;font-size:2rem;">
          <i class="bi <%= code == 404 ? "bi-compass" : (code == 403 ? "bi-shield-lock" : "bi-exclamation-triangle") %>"></i>
        </div>
        <span class="mono text-accent fw-semibold" style="font-size:0.85rem;letter-spacing:2px;">ERROR <%=code%></span>
        <h2 class="mt-2 mb-3 fw-bold"><%=title%></h2>
        <p class="text-muted mb-4"><%=message%></p>
        <div class="d-flex justify-content-center gap-2 flex-wrap">
          <a href="<%=homeUrl%>" class="btn-primary">
            <i class="bi bi-house-door me-1"></i> <%=homeLabel%>
          </a>
          <button type="button" class="btn-outline" onclick="history.back()">
            <i class="bi bi-arrow-left me-1"></i> Go Back
          </button>
        </div>
      </div>
    </div>
  </div>
</main>

<%@include file="footer.jsp" %>
</body>
</html>
