package com.project.Course.Registration.System.controller;

import com.project.Course.Registration.System.model.Student;
import com.project.Course.Registration.System.model.CourseRegistory;
import com.project.Course.Registration.System.repository.CourseRegistoryRepo;
import com.project.Course.Registration.System.repository.StudentRepository;
import com.project.Course.Registration.System.service.StudentService;
import com.project.Course.Registration.System.service.EmailService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Controller
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CourseRegistoryRepo courseRegistoryRepo;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private EmailService emailService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // show login page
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

    // show signup page
    @GetMapping("/student/signup")
    public String showSignupPage() {
        return "student-signup";
    }

    // handle signup
    @PostMapping("/student/signup")
    public String signup(@ModelAttribute Student student, Model model) {
        boolean success = studentService.registerStudent(student);
        if (!success) {
            model.addAttribute("error", "Email already registered. Please login.");
            return "student-signup";
        }

        // ✅ Also save basic data to CourseRegistory table (phone will be null until profile update)
        CourseRegistory reg = new CourseRegistory();
        reg.setName(student.getName());
        reg.setEmail(student.getEmail());
        reg.setPhone(student.getPhone());
        courseRegistoryRepo.save(reg);

        model.addAttribute("message", "Signup successful! Please login now.");
        return "student";
    }

    // handle login
    @PostMapping("/student-login")
    public String studentLogin(@RequestParam("name") String name,
                               @RequestParam("password") String password,
                               HttpServletRequest request) {

        Student existing = studentService.loginStudent(name, password);
        if (existing == null) {
            return "redirect:/student?error=true";
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("isStudentLoggedIn", true);
        session.setAttribute("studentName", existing.getName());
        session.setAttribute("studentEmail", existing.getEmail());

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

        String email = (String) session.getAttribute("studentEmail");
        Student student = studentService.findByEmail(email);

        model.addAttribute("studentName", session.getAttribute("studentName"));
        model.addAttribute("studentEmail", session.getAttribute("studentEmail"));
        model.addAttribute("student", student);

        return "student-dashboard";
    }

    @PostMapping("/student/updateProfile")
    public String updateProfile(
            @RequestParam("dob") String dob,
            @RequestParam("degree") String degree,
            @RequestParam("passedOutYear") String passedOutYear,
            @RequestParam("phone") String phone,
            @RequestParam(value = "profilePhoto", required = false) MultipartFile file,
            HttpServletRequest request,
            Model model) {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("studentEmail") == null) {
            return "redirect:/student?error=true";
        }

        String email = (String) session.getAttribute("studentEmail");
        Student student = studentService.findByEmail(email);
        if (student == null) {
            return "redirect:/student?error=true";
        }

        try {
            student.setDob(dob);
            student.setDegree(degree);
            student.setPassedOutYear(passedOutYear);
            student.setPhone(phone);

            
            if (file != null && !file.isEmpty()) {
                String uploadDir = System.getProperty("user.dir") + "/uploads/";
                File dir = new File(uploadDir);
                if (!dir.exists()) dir.mkdirs();

                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                File destFile = new File(dir, fileName);
                file.transferTo(destFile);

                student.setProfilePhoto("/uploads/" + fileName);
            }

            studentService.save(student);

            List<CourseRegistory> registrations = courseRegistoryRepo.findByEmail(email);
            if (registrations != null && !registrations.isEmpty()) {
                for (CourseRegistory reg : registrations) {
                    reg.setPhone(phone);
                    courseRegistoryRepo.save(reg);
                }
            }

            model.addAttribute("student", student);
            model.addAttribute("message", "Profile updated successfully!");
            return "student-profile";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("student", student);
            model.addAttribute("error", "Something went wrong while updating profile!");
            return "student-profile";
        }
    }

    @GetMapping("/student/profile")
    public String showStudentProfile(HttpServletRequest request, Model model) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("studentEmail") == null) {
            return "redirect:/student?error=true";
        }

        String email = (String) session.getAttribute("studentEmail");
        Student student = studentService.findByEmail(email);
        model.addAttribute("student", student);

        return "student-profile";
    }

    // ✅ Updated Change Password using session
    @PostMapping("/student/change-password")
    @ResponseBody
    public String changePassword(@RequestBody Map<String, String> payload, HttpSession session) {

        String email = (String) session.getAttribute("studentEmail");
        if (email == null) return "❌ Session expired. Please login again.";

        Student student = studentRepository.findByEmail(email);
        if (student == null) return "❌ Student not found";

        String oldPassword = payload.get("oldPassword");
        String newPassword = payload.get("newPassword");

        if (!passwordEncoder.matches(oldPassword, student.getPassword())) {
            return "❌ Current password is incorrect";
        }

        student.setPassword(passwordEncoder.encode(newPassword));
        studentRepository.save(student);

        return "✅ Password changed successfully!";
    }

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

    // ================== FORGOT PASSWORD ==================
    @GetMapping("/student/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password"; // create forgot-password.html or .jsp
    }

    @PostMapping("/student/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, Model model) {

        Student student = studentService.findByEmail(email);
        if (student == null) {
            model.addAttribute("error", "Email not found!");
            return "forgot-password";
        }

        // Generate temporary password
        String tempPassword = generateTempPassword();
        student.setPassword(passwordEncoder.encode(tempPassword));
        studentService.save(student);

        // Send email
        String subject = "Course Registration System - Password Reset";
        String body = "Hi " + student.getName() + ",\n\n"
                    + "Your temporary password is: " + tempPassword + "\n"
                    + "Please login and change your password immediately.\n\n"
                    + "Regards,\nCourse Registration Team";

        emailService.sendMail(student.getEmail(), subject, body);

        model.addAttribute("success", "Temporary password sent to your email!");
        return "forgot-password";
    }

    private String generateTempPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%&!";
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
