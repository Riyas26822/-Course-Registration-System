package com.project.Course.Registration.System.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        
        registry.addInterceptor(new AdminSessionInterceptor())
                .addPathPatterns("/admin-dashboard", "/add-course", "/enrolled-students");

        
        registry.addInterceptor(new StudentSessionInterceptor())
                .addPathPatterns("/student-dashboard");
    }

    // ---------------- ADMIN ----------------
    class AdminSessionInterceptor implements HandlerInterceptor {
        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("isAdminLoggedIn") == null) {
                response.sendRedirect("/admin?error=sessionExpired");
                return false;
            }
            setNoCacheHeaders(response);
            return true;
        }
    }

    // ---------------- STUDENT ----------------
    class StudentSessionInterceptor implements HandlerInterceptor {
        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("isStudentLoggedIn") == null) {
                response.sendRedirect("/student?error=sessionExpired");
                return false;
            }
            setNoCacheHeaders(response);
            return true;
        }
    }

    // ---------------- COMMON ----------------
    private void setNoCacheHeaders(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
    }
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Map /uploads/** → filesystem uploads folder
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/");
    }
}
