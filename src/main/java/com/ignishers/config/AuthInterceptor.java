package com.ignishers.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.ignishers.enums.Role;
import com.ignishers.pojo.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Lightweight session & role guard for customer and admin routes.
 * Prevents unauthenticated access and role cross-access before controllers execute.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.startsWith(contextPath) ? uri.substring(contextPath.length()) : uri;

        if (user == null) {
            response.sendRedirect(contextPath + "/login");
            return false;
        }

        boolean isAdminRoute = path.startsWith("/admin")
                || path.startsWith("/amdstock")
                || path.startsWith("/getstock")
                || path.startsWith("/updateStockPrice")
                || path.startsWith("/editcustomers")
                || path.startsWith("/amdcustomer")
                || path.startsWith("/amdcst")
                || path.startsWith("/getcustomer")
                || path.startsWith("/getcst")
                || path.startsWith("/getallcst")
                || path.startsWith("/verifypage")
                || path.startsWith("/updateAccountStatus");

        if (isAdminRoute && user.getRole() != Role.ADMIN) {
            response.sendRedirect(contextPath + "/customerhome");
            return false;
        }

        if (!isAdminRoute && user.getRole() != Role.CUSTOMER) {
            response.sendRedirect(contextPath + "/adminhome");
            return false;
        }

        return true;
    }
}
