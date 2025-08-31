package com.project.Course.Registration.System.controller;

import com.project.Course.Registration.System.model.Admin;
import com.project.Course.Registration.System.repository.AdminRepo;
import com.project.Course.Registration.System.service.AdminService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminController {
    
    @Autowired
    private AdminService adminService;


    @GetMapping("/admin")
    public String adminLoginPage(@RequestParam(value = "logout", required = false) String logout,
                                 @RequestParam(value = "error", required = false) String error,
                                 @RequestParam(value = "sessionExpired", required = false) String sessionExpired,
                                 Model model,
                                 HttpServletResponse response) {

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        if (logout != null) model.addAttribute("message", "✅ You have logged out successfully.");
        if (error != null) model.addAttribute("error", "❌ Invalid username or password!");
        if (sessionExpired != null) model.addAttribute("error", "⚠️ Session expired. Please login again.");

        return "admin";
    }

    @PostMapping("/adminLogin")
    public String adminLogin(@RequestParam("username") String username,
                             @RequestParam("password") String password,
                             HttpSession session) {

        if (adminService.validateAdmin(username, password)) {
            session.setAttribute("isAdminLoggedIn", true);
            session.setAttribute("adminUsername", username);
            return "redirect:/admin-dashboard";
        }
        return "redirect:/admin?error=true";
    }

    @GetMapping("/admin-dashboard")
    public String adminDashboard(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        if (session == null || session.getAttribute("isAdminLoggedIn") == null) {
            return "redirect:/admin?sessionExpired=true";
        }
        return "admin-dashboard";
    }

    @GetMapping("/change-password")
    public String changePasswordPage(HttpSession session, HttpServletResponse response) {
        if (session == null || session.getAttribute("isAdminLoggedIn") == null) {
            return "redirect:/admin?sessionExpired=true";
        }

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        return "change-password";
    }

    
    @PostMapping("/update-password")
    public String updatePassword(@RequestParam("oldPassword") String oldPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 HttpSession session,
                                 Model model) {
        if (session == null || session.getAttribute("isAdminLoggedIn") == null) {
            return "redirect:/admin?sessionExpired=true";
        }

        String username = (String) session.getAttribute("adminUsername");
        Admin admin = adminService.findByUsername(username);

        if (admin == null) {
            model.addAttribute("error", "❌ Admin not found.");
            return "change-password";
        }

        // Check old password
        if (!adminService.validateAdmin(username, oldPassword)) {
            model.addAttribute("error", "❌ Old password is incorrect.");
            return "change-password";
        }

        // Check new password match
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "❌ New password and Confirm password do not match.");
            return "change-password";
        }

        // Save new password
        adminService.updatePassword(username, newPassword);
        model.addAttribute("message", "✅ Password updated successfully!");

        return "change-password";
    }

    @GetMapping("/check-session")
    public ResponseEntity<Void> checkSession(HttpSession session) {
        if (session == null || session.getAttribute("isAdminLoggedIn") == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        return "redirect:/admin?logout=true";
    }
}
