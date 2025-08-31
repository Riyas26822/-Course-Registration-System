package com.project.Course.Registration.System.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.project.Course.Registration.System.model.Course;
import com.project.Course.Registration.System.model.CourseRegistory;
import com.project.Course.Registration.System.service.CourseService;
import com.project.Course.Registration.System.service.EmailService;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/courses") 
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private EmailService emailService;

    @GetMapping
    public List<Course> availableCourses() {
        return courseService.availableCourses();
    }

    @GetMapping("/enrolled")
    public List<CourseRegistory> enrolledStudents() {
        return courseService.enrolledCourses();
    }
    
    @GetMapping("/student/{emailId}/enrolled")
    public List<CourseRegistory> getStudentEnrolledCourses(@PathVariable String emailId) {
        return courseService.getEnrolledCoursesByStudent(emailId);
    }

    @PostMapping("/register")
    public String enrolledCourse(@RequestBody CourseRegistory courseRegistory) {
        courseService.enrollcourse(courseRegistory);

        try {
            emailService.sendMail(
                courseRegistory.getEmailId(),
                "Course Enrollment Confirmation",
                "Hello " + courseRegistory.getName() +
                ",\n\nYou have successfully enrolled in the course: " + courseRegistory.getCourseName() +
                ".\n\nThank you for registering!"
            );

            emailService.sendMail(
                "riyasahamedmechb70@gmail.com",
                "New Course Enrollment",
                "Student " + courseRegistory.getName() + 
                " (" + courseRegistory.getEmailId() + ")" +
                " has enrolled in: " + courseRegistory.getCourseName()
            );
        } catch (Exception e) {
            return "Enrollment successful, but failed to send emails: " + e.getMessage();
        }

        return "Congratulations! " + courseRegistory.getName() +
               ", enrollment successful for " + courseRegistory.getCourseName();
    }

    @PostMapping("/add")
    public String addCourse(@RequestBody Course course) {
        courseService.addCourse(course);
        return "Course added: " + course.getCourseName();
    }

    @PutMapping("/update/{id}")
    public String updateCourse(@PathVariable Long id, @RequestBody Course updatedCourse) {
        courseService.updateCourse(id, updatedCourse);
        return "Course updated successfully!";
    }

    @DeleteMapping("/delete/{id}")
    public String deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return "Course deleted successfully!";
    }
    
    @DeleteMapping("/enrolled/{id}")
    public String deleteEnrolledStudent(@PathVariable Integer id) {
        try {
            courseService.deleteEnrolledStudent(id);
            return "Enrolled student deleted successfully!";
        } catch (Exception e) {
            return "Error deleting student: " + e.getMessage();
        }
    }
}
