<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%
  String navCtx = request.getContextPath();
  String navUri = request.getRequestURI();
%>
<nav class="navbar navbar-expand-lg">
  <div class="container">
    <a class="navbar-brand" href="<%=navCtx%>/index">Vesta<span>Trade</span></a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#nav"><i class="bi bi-list"></i></button>
    <div class="collapse navbar-collapse" id="nav">
      <ul class="navbar-nav mx-auto gap-1">
        <li class="nav-item"><a class="nav-link <%= navUri.endsWith("/") || navUri.contains("index") ? "active" : "" %>" href="<%=navCtx%>/index">Home</a></li>
        <li class="nav-item"><a class="nav-link <%= navUri.contains("markets") ? "active" : "" %>" href="<%=navCtx%>/markets">Markets</a></li>
        <li class="nav-item"><a class="nav-link <%= navUri.contains("about") ? "active" : "" %>" href="<%=navCtx%>/about">About</a></li>
        <li class="nav-item"><a class="nav-link <%= navUri.contains("pricing") ? "active" : "" %>" href="<%=navCtx%>/pricing">Pricing</a></li>
        <li class="nav-item"><a class="nav-link <%= navUri.contains("contact") ? "active" : "" %>" href="<%=navCtx%>/contact">Contact</a></li>
      </ul>
      <div class="d-flex gap-2 mt-2 mt-lg-0">
        <a href="<%=navCtx%>/login" class="nav-link btn-login">Log In</a>
        <a href="<%=navCtx%>/signup" class="nav-link btn-signup">Get Started</a>
      </div>
    </div>
  </div>
</nav>
