package com.alperen.kitapsatissistemi.controller;

import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.WebRequest;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Özel hata sayfalarını yönetmek için controller
 */
@Controller
public class CustomErrorController implements ErrorController {

    private final ErrorAttributes errorAttributes;

    public CustomErrorController(ErrorAttributes errorAttributes) {
        this.errorAttributes = errorAttributes;
    }

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        
        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());
            
            model.addAttribute("timestamp", LocalDateTime.now());
            model.addAttribute("status", statusCode);
            model.addAttribute("error", HttpStatus.valueOf(statusCode).getReasonPhrase());
            model.addAttribute("message", "Bir hata oluştu");
            model.addAttribute("path", request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI));
            
            if (statusCode == HttpStatus.NOT_FOUND.value()) {
                return "error/404";
            } else if (statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                return "error/500";
            } else if (statusCode == HttpStatus.FORBIDDEN.value()) {
                return "error/403";
            } else if (statusCode == HttpStatus.UNAUTHORIZED.value()) {
                return "error/401";
            } else if (statusCode == HttpStatus.BAD_REQUEST.value()) {
                return "error/400";
            } else if (statusCode == 429) { // Too Many Requests
                return "error/429";
            }
        }
        
        return "error/500";
    }

    @GetMapping("/error/400")
    public String badRequest(Model model) {
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("status", 400);
        model.addAttribute("error", "Bad Request");
        model.addAttribute("message", "Geçersiz istek");
        return "error/400";
    }

    @GetMapping("/error/401")
    public String unauthorized(Model model) {
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("status", 401);
        model.addAttribute("error", "Unauthorized");
        model.addAttribute("message", "Giriş yapmanız gerekiyor");
        return "error/401";
    }

    @GetMapping("/error/403")
    public String forbidden(Model model) {
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("status", 403);
        model.addAttribute("error", "Forbidden");
        model.addAttribute("message", "Bu sayfaya erişim yetkiniz yok");
        return "error/403";
    }

    @GetMapping("/error/404")
    public String notFound(Model model) {
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("status", 404);
        model.addAttribute("error", "Not Found");
        model.addAttribute("message", "Aradığınız sayfa bulunamadı");
        return "error/404";
    }

    @GetMapping("/error/429")
    public String tooManyRequests(Model model) {
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("status", 429);
        model.addAttribute("error", "Too Many Requests");
        model.addAttribute("message", "Çok fazla istek gönderdiniz. Lütfen daha sonra tekrar deneyin.");
        return "error/429";
    }

    @GetMapping("/error/500")
    public String serverError(Model model) {
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("status", 500);
        model.addAttribute("error", "Internal Server Error");
        model.addAttribute("message", "Sunucu hatası oluştu");
        return "error/500";
    }
}