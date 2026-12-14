package com.ignishers.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns(
                        // Customer routes
                        "/customerhome",
                        "/portfolio",
                        "/wallet",
                        "/orderhistory",
                        "/editprofile",
                        "/trading",
                        "/processTrade",
                        "/addFunds",
                        "/withdrawFunds",
                        "/updatePassword",
                        "/updateDP",
                        // Admin routes
                        "/adminhome",
                        "/adminstock",
                        "/amdstock",
                        "/getstock",
                        "/getstockdetail",
                        "/updateStockPrice",
                        "/editcustomers",
                        "/amdcustomer",
                        "/amdcst",
                        "/getcustomer",
                        "/getcst",
                        "/getallcst",
                        "/verifypage",
                        "/updateAccountStatus"
                );
    }
}
