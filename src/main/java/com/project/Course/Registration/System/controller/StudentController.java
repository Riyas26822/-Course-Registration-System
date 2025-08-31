package com.project.Course.Registration.System.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class StudentController {

    @GetMapping("/student")
    public String studentLoginPage(@RequestParam(value = "error", required = false) String error,
                                   @RequestParam(value = "logout", required = false) String logout,
                                   Model model,
                                   HttpServletResponse response) {

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        if (error != null) {
            model.addAttribute("error", "Invalid login. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out.");
        }

        return "student";
    }

    @PostMapping("/student-login")
    public String studentLogin(@RequestParam("name") String name,
                               @RequestParam("email") String email,
                               HttpServletRequest request) {
        if (name == null || name.isBlank() || email == null || email.isBlank()) {
            return "redirect:/student?error=true";
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("isStudentLoggedIn", true);
        session.setAttribute("studentName", name);
        session.setAttribute("studentEmail", email);

        return "redirect:/student-dashboard";
    }

    @GetMapping("/student-dashboard")
    public String studentDashboard(HttpServletRequest request,
                                   HttpServletResponse response,
                                   Model model) {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("isStudentLoggedIn") == null) {
            return "redirect:/student?error=true"; 
        }

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        model.addAttribute("studentName", session.getAttribute("studentName"));
        model.addAttribute("studentEmail", session.getAttribute("studentEmail"));

        return "student-dashboard";
    }

    // Logout (use POST for safety)
    @PostMapping("/student-logout")
    public String studentLogout(HttpServletRequest request,
                                HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        return "redirect:/student?logout=true";
    }

    @GetMapping("/checkStudentSession")
    public ResponseEntity<Void> checkStudentSession(HttpSession session) {
        if (session == null || session.getAttribute("isStudentLoggedIn") == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok().build();
    }
}
