package com.ignishers.exception;

import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Replaces Spring Boot's default Whitelabel Error Page for container-level errors (404, 403, 405, 500).
 */
@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object statusAttr = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int statusCode = 500;
        if (statusAttr != null) {
            try {
                statusCode = Integer.parseInt(statusAttr.toString());
            } catch (NumberFormatException ignored) {
                statusCode = 500;
            }
        }

        String title;
        String message;
        switch (statusCode) {
            case 400:
                title = "Bad Request";
                message = "The request could not be processed. Please verify your input and try again.";
                break;
            case 403:
                title = "Access Denied";
                message = "You do not have permission to view this page.";
                break;
            case 404:
                title = "Page Not Found";
                message = "The page or resource you requested could not be found.";
                break;
            case 405:
                title = "Method Not Allowed";
                message = "This action cannot be accessed directly in that way. Please use the navigation menu.";
                break;
            default:
                title = "Something Went Wrong";
                message = "We ran into an unexpected issue. Please try again in a moment.";
                break;
        }

        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessage", message);
        return "error";
    }
}
