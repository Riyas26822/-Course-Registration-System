package com.project.Course.Registration.System.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.Course.Registration.System.model.Admin;
import com.project.Course.Registration.System.model.Course;
import com.project.Course.Registration.System.model.CourseRegistory;
import com.project.Course.Registration.System.repository.AdminRepo;
import com.project.Course.Registration.System.repository.CourseRegistoryRepo;
import com.project.Course.Registration.System.repository.CourseRepo;

@Service
public class AdminService {

    @Autowired
    private AdminRepo adminRepo;

    @Autowired
    private CourseRepo courseRepo;

    @Autowired
    private CourseRegistoryRepo courseRegistoryRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Admin login & validation
    public Admin findByUsername(String username) {
        return adminRepo.findByUsername(username);
    }

    public boolean validateAdmin(String username, String password) {
        Admin admin = adminRepo.findByUsername(username);
        if (admin != null) {
            return passwordEncoder.matches(password, admin.getPassword());
        }
        return false;
    }

    public void updatePassword(String username, String newPassword) {
        Admin admin = adminRepo.findByUsername(username);
        if (admin != null) {
            admin.setPassword(passwordEncoder.encode(newPassword));
            adminRepo.save(admin);
        }
    }

    //  Admin: add a new course
    public void addCourse(Course course) {
        courseRepo.save(course);
    }

    public Course getCourseById(Long id) {
        return courseRepo.findById(id).orElse(null);
    }

    // Admin: update existing course
    public void updateCourse(Long id, Course updatedCourse) {
        Course course = courseRepo.findById(id)
                        .orElseThrow(() -> new RuntimeException("Course not found"));
        course.setCourseName(updatedCourse.getCourseName());
        course.setDescription(updatedCourse.getDescription());
        course.setTrainer(updatedCourse.getTrainer());
        course.setDurationInWeeks(updatedCourse.getDurationInWeeks());
        course.setPrice(updatedCourse.getPrice());
        course.setImageUrl(updatedCourse.getImageUrl());
        courseRepo.save(course);
    }

    //  Admin: delete course
    public void deleteCourse(Long id) {
        if(courseRepo.existsById(id)) courseRepo.deleteById(id);
    }

    // Admin: get all enrolled students (only active shown, expired auto deleted from admin)
    public List<CourseRegistory> getAllEnrolledStudents() {
        List<CourseRegistory> all = courseRegistoryRepo.findAll();
        List<CourseRegistory> active = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (CourseRegistory reg : all) {
            Course course = courseRepo.findByCourseName(reg.getCourseName());
            if (course == null || reg.getEnrolledDate() == null) continue;

            LocalDate endDate = reg.getEnrolledDate().plusWeeks(course.getDurationInWeeks());

            if (!today.isBefore(endDate)) {
                reg.setStatus("COMPLETED");
                courseRegistoryRepo.save(reg); // update status for student view
                courseRegistoryRepo.delete(reg); // remove from admin active list
            } else {
                active.add(reg); // still active
            }
        }
        return active;
    }

    // Admin: delete an enrolled student manually
    public void deleteEnrolledStudent(Long id) {
        if(courseRegistoryRepo.existsById(id)) {
            courseRegistoryRepo.deleteById(id);
        }
    }
}
