package com.project.Course.Registration.System.controller;

import com.project.Course.Registration.System.model.Course;
import com.project.Course.Registration.System.model.CourseRegistory;
import com.project.Course.Registration.System.model.Student;
import com.project.Course.Registration.System.service.AdminService;
import com.project.Course.Registration.System.service.StudentService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Controller
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private StudentService studentService;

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
    public String adminDashboard(@RequestParam(value = "success", required = false) String success,
                                 HttpServletRequest request, HttpServletResponse response,
                                 Model model) {
        HttpSession session = request.getSession(false);

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        if (session == null || session.getAttribute("isAdminLoggedIn") == null) {
            return "redirect:/admin?sessionExpired=true";
        }

        if (success != null) {
            model.addAttribute("successMessage", success);
        }

        return "admin-dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        return "redirect:/admin?logout=true";
    }

    @GetMapping("/add-course")
    public String addCoursePage(HttpSession session, HttpServletResponse response) {
        if (session == null || session.getAttribute("isAdminLoggedIn") == null) {
            return "redirect:/admin?sessionExpired=true";
        }
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        return "add-course";
    }

    @PostMapping("/courses/add")
    public String addCourseForm(@RequestParam("courseName") String courseName,
                                @RequestParam("description") String description,
                                @RequestParam("trainer") String trainer,
                                @RequestParam("durationInWeeks") int durationInWeeks,
                                @RequestParam("price") double price,
                                @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                Model model) {
        try {
            Course course = new Course();
            course.setCourseName(courseName);
            course.setDescription(description);
            course.setTrainer(trainer);
            course.setDurationInWeeks(durationInWeeks);
            course.setPrice(price);

            if (imageFile != null && !imageFile.isEmpty()) {
                String uploadDir = System.getProperty("user.dir") + "/uploads/";
                java.io.File dir = new java.io.File(uploadDir);
                if (!dir.exists()) dir.mkdirs();

                String filePath = uploadDir + imageFile.getOriginalFilename();
                java.io.File dest = new java.io.File(filePath);
                imageFile.transferTo(dest);

                course.setImageUrl("/uploads/" + imageFile.getOriginalFilename());
            }

            adminService.addCourse(course);
            model.addAttribute("successMsg", "✅ Course added successfully!");
        } catch (Exception e) {
            model.addAttribute("errorMsg", "❌ Failed to add course: " + e.getMessage());
        }
        return "add-course";
    }

    @GetMapping("/edit-course")
    public String editCoursePage(@RequestParam Long id, Model model) {
        model.addAttribute("courseId", id);
        return "edit-course";
    }

    @GetMapping("/admin/courses/{id}")
    @ResponseBody
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        Course course = adminService.getCourseById(id);
        if (course != null) {
            return ResponseEntity.ok(course);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/courses/update/{id}")
    public String updateCourse(@PathVariable Long id,
                               @RequestParam("courseName") String courseName,
                               @RequestParam("description") String description,
                               @RequestParam("trainer") String trainer,
                               @RequestParam("durationInWeeks") int durationInWeeks,
                               @RequestParam("price") double price,
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        try {
            Course existingCourse = adminService.getCourseById(id);
            if (existingCourse == null) {
                return "redirect:/admin/dashboard?error=Course not found!";
            }

            existingCourse.setCourseName(courseName);
            existingCourse.setDescription(description);
            existingCourse.setTrainer(trainer);
            existingCourse.setDurationInWeeks(durationInWeeks);
            existingCourse.setPrice(price);

            if (imageFile != null && !imageFile.isEmpty()) {
                String uploadDir = System.getProperty("user.dir") + "/uploads/";
                java.io.File dir = new java.io.File(uploadDir);
                if (!dir.exists()) dir.mkdirs();

                String filePath = uploadDir + imageFile.getOriginalFilename();
                java.io.File dest = new java.io.File(filePath);
                imageFile.transferTo(dest);

                existingCourse.setImageUrl("/uploads/" + imageFile.getOriginalFilename());
            }
            adminService.updateCourse(id, existingCourse);

        } catch (Exception e) {
            return "redirect:/admin/dashboard?error=" + e.getMessage();
        }
        return "redirect:/admin/dashboard?success=Course updated successfully!";
    }


    @DeleteMapping("/courses/delete/{id}")
    public String deleteCourse(@PathVariable Long id) {
        adminService.deleteCourse(id);
        return "redirect:/admin/dashboard?success=Course deleted successfully!";
    }

    @GetMapping("/admin/courses/enrolled")
    @ResponseBody
    public List<Map<String, Object>> viewEnrolledStudents() {
        List<CourseRegistory> students = adminService.getAllEnrolledStudents(); // active only
        List<Map<String,Object>> result = new ArrayList<>();

        for (CourseRegistory s : students) {
            Map<String,Object> m = new HashMap<>();
            m.put("id", s.getId());
            m.put("name", s.getName());
            m.put("email", s.getEmail() != null ? s.getEmail() : "N/A");

            String phone = s.getPhone();
            if (phone == null || phone.isBlank()) {
                Student st = studentService.findByEmail(s.getEmail());
                if (st != null && st.getPhone() != null && !st.getPhone().isBlank()) {
                    phone = st.getPhone();
                }
            }
            m.put("phone", phone != null ? phone : "N/A");
            m.put("courseName", s.getCourseName());

            result.add(m);
        }
        return result;
    }

    @DeleteMapping("/admin/courses/enrolled/{id}")
    public String deleteEnrolledStudent(@PathVariable Long id) {
        adminService.deleteEnrolledStudent(id);
        return "redirect:/admin/courses/enrolled?success=Student deleted successfully!";
    }

    @GetMapping("/change-password")
    public String changePasswordPage(HttpSession session, Model model) {
        if (session == null || session.getAttribute("isAdminLoggedIn") == null) {
            return "redirect:/admin?sessionExpired=true";
        }
        return "change-password";
    }

    @PostMapping("/change-password")
    public String changePasswordSubmit(@RequestParam("currentPassword") String currentPassword,
                                       @RequestParam("newPassword") String newPassword,
                                       @RequestParam("confirmPassword") String confirmPassword,
                                       HttpSession session,
                                       Model model) {

        if (session == null || session.getAttribute("isAdminLoggedIn") == null) {
            return "redirect:/admin?sessionExpired=true";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "❌ New password and confirm password do not match!");
            return "change-password";
        }

        String username = (String) session.getAttribute("adminUsername");
        if (adminService.validateAdmin(username, currentPassword)) {
            adminService.updatePassword(username, newPassword);
            model.addAttribute("successMessage", "✅ Password updated successfully!");
        } else {
            model.addAttribute("errorMessage", "❌ Current password is incorrect!");
        }

        return "change-password";
    }
}
