package com.ignishers.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Basic, clean global exception handler so users see a friendly error page
 * instead of Spring Boot's Whitelabel Error Page or raw stack traces.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleNotFound(NoResourceFoundException ex, HttpServletResponse response) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        return buildErrorView(404, "Page Not Found", "The page you are looking for does not exist or has been moved.");
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            IllegalArgumentException.class
    })
    public ModelAndView handleBadRequest(Exception ex, HttpServletResponse response) {
        log.warn("Bad request: {}", ex.getMessage());
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        return buildErrorView(400, "Invalid Request", "Some required details were missing or invalid. Please check your input and try again.");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView handleMaxUploadSize(MaxUploadSizeExceededException ex, HttpServletResponse response) {
        response.setStatus(HttpStatus.PAYLOAD_TOO_LARGE.value());
        return buildErrorView(413, "File Too Large", "The uploaded file exceeds the maximum allowed size of 2 MB.");
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGenericException(Exception ex, HttpServletResponse response) {
        log.error("Unhandled application error", ex);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        return buildErrorView(500, "Something Went Wrong", "An unexpected error occurred while processing your request. Please try again shortly.");
    }

    private ModelAndView buildErrorView(int status, String title, String message) {
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("statusCode", status);
        mv.addObject("errorTitle", title);
        mv.addObject("errorMessage", message);
        return mv;
    }
}
