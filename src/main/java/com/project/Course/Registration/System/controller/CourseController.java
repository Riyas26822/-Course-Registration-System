package com.project.Course.Registration.System.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.project.Course.Registration.System.model.Course;
import com.project.Course.Registration.System.model.CourseRegistory;
import com.project.Course.Registration.System.model.Student;
import com.project.Course.Registration.System.service.CourseService;
import com.project.Course.Registration.System.service.EmailService;
import com.project.Course.Registration.System.service.StudentService;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private StudentService studentService;

    private final String adminEmail = "riyasahamedmechb70@gmail.com";

    @GetMapping
    public List<Course> availableCourses() {
        return courseService.availableCourses();
    }

    @GetMapping("/student/{emailId}/enrolled")
    public List<CourseRegistory> getStudentEnrolledCourses(@PathVariable String emailId) {
        return courseService.getEnrolledCoursesByStudent(emailId);
    }

    @GetMapping("/student/{emailId}/available")
    public List<Course> getAvailableCoursesForStudent(@PathVariable String emailId) {
        return courseService.getAvailableCoursesForStudent(emailId);
    }

    @GetMapping("/student/{emailId}/past")
    public List<CourseRegistory> getStudentPastCourses(@PathVariable String emailId) {
        return courseService.getPastCoursesByStudent(emailId);
    }

    @PostMapping("/register")
    public String enrolledCourse(@RequestBody CourseRegistory courseRegistory) {
        if (courseRegistory.getEmail() == null && courseRegistory.getEmailId() != null)
            courseRegistory.setEmail(courseRegistory.getEmailId());
        if (courseRegistory.getEmailId() == null && courseRegistory.getEmail() != null)
            courseRegistory.setEmailId(courseRegistory.getEmail());

        courseRegistory.setEnrolledDate(java.time.LocalDate.now());
        courseRegistory.setStatus("ENROLLED");
        courseService.enrollCourse(courseRegistory);

        try {
            Student student = studentService.getStudentByEmail(courseRegistory.getEmail());
            String studentName = (student != null && student.getName() != null) ? student.getName() : "Student";
            String studentPhone = (student != null && student.getPhone() != null) ? student.getPhone() : "N/A";

            emailService.sendMail(
                courseRegistory.getEmail(),
                "Course Enrollment Confirmation",
                "Hello " + studentName +
                ",\n\nYou have successfully enrolled in the course: " + courseRegistory.getCourseName()
            );

            emailService.sendMail(
                adminEmail,
                "New Course Enrollment",
                "Student " + studentName + " (" + courseRegistory.getEmail() + ", " + studentPhone + 
                ") has enrolled in: " + courseRegistory.getCourseName()
            );

        } catch (Exception e) {
            return "Enrollment successful, but failed to send emails: " + e.getMessage();
        }

        return "Congratulations! " + courseRegistory.getName() +
               ", enrollment successful for " + courseRegistory.getCourseName();
    }

    @PostMapping("/unregister")
    public String cancelEnrollment(@RequestBody CourseRegistory reg) {
        try {
            Student student = studentService.getStudentByEmail(reg.getEmailId());
            String studentName = (student != null && student.getName() != null) ? student.getName() : "Student";
            String studentEmail = (student != null && student.getEmail() != null) ? student.getEmail() : reg.getEmailId();
            String studentPhone = (student != null && student.getPhone() != null) ? student.getPhone() : "N/A";

            courseService.cancelEnrollment(reg.getEmailId(), reg.getCourseName());

            emailService.sendMail(
                studentEmail,
                "Course Cancellation Confirmation",
                "Hello " + studentName + ",\n\nYou have successfully cancelled your enrollment for the course: "
                + reg.getCourseName() + ".\n\nRegards,\nCourse Registration Team"
            );

            emailService.sendMail(
                adminEmail,
                "Student Cancelled Course",
                "Student " + studentName + " (" + studentEmail + ", " + studentPhone + 
                ") has cancelled the course: " + reg.getCourseName()
            );

            return "✅ Cancelled successfully and emails sent!";
        } catch (Exception e) {
            return "❌ Failed to cancel: " + e.getMessage();
        }
    }

    @GetMapping("/enrolled")
    public List<CourseRegistory> getAllEnrollments() {
        return courseService.getAllActiveEnrollments();
    }

    @GetMapping("/student/courses/{id}")
    public Course getCourseById(@PathVariable Long id) {
        return courseService.getCourseById(id);
    }
    
    @GetMapping("/check-expired")
    public String checkExpired() {
        courseService.updateExpiredEnrollmentsDaily();
        return "✅ Expired courses updated at " + java.time.LocalDateTime.now();
    }
}
