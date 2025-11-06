package com.project.Course.Registration.System.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.project.Course.Registration.System.model.Course;
import com.project.Course.Registration.System.model.CourseRegistory;
import com.project.Course.Registration.System.repository.CourseRegistoryRepo;
import com.project.Course.Registration.System.repository.CourseRepo;

import jakarta.annotation.PostConstruct;

@Service
public class CourseService {

    @Autowired
    private CourseRepo courseRepo;

    @Autowired
    private CourseRegistoryRepo courseRegistoryRepo;

    @PostConstruct
    public void runOnStartup() {
        updateExpiredEnrollmentsDaily();
    }

    @Scheduled(cron = "0 0 2 * * *")
    public void updateExpiredEnrollmentsDaily() {
        List<CourseRegistory> all = courseRegistoryRepo.findAll();
        LocalDate today = LocalDate.now();

        for (CourseRegistory reg : all) {
            Course course = courseRepo.findByCourseName(reg.getCourseName());
            if (course == null && reg.getExpiryDate() == null) continue;

            LocalDate endDate = null;
            if (reg.getExpiryDate() != null) {
                endDate = reg.getExpiryDate();
            } else if (reg.getEnrolledDate() != null && course != null) {
                endDate = reg.getEnrolledDate().plusWeeks(course.getDurationInWeeks());
            } else {
                continue;
            }

            if (!today.isBefore(endDate)) {
                if (!"COMPLETED".equals(reg.getStatus())) {
                    reg.setStatus("COMPLETED");
                    reg.setExpiryDate(endDate);
                    courseRegistoryRepo.save(reg);
                }
            }
        }
        System.out.println("✅ Expired enrollments updated at: " + java.time.LocalDateTime.now());
    }

    public List<Course> availableCourses() {
        return courseRepo.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id " + id));
    }

    public void enrollCourse(CourseRegistory courseRegistory) {
        courseRegistory.setStatus("ENROLLED");

        if (courseRegistory.getEnrolledDate() == null) {
            courseRegistory.setEnrolledDate(LocalDate.now());
        }

        Course course = courseRepo.findByCourseName(courseRegistory.getCourseName());
        if (course != null) {
            LocalDate expiry = courseRegistory.getEnrolledDate().plusWeeks(course.getDurationInWeeks());
            courseRegistory.setExpiryDate(expiry);
        }

        courseRegistoryRepo.save(courseRegistory);
    }

    public List<CourseRegistory> getEnrolledCoursesByStudent(String emailId) {
        updateExpiredEnrollmentsDaily();
        List<CourseRegistory> all = courseRegistoryRepo.findByEmail(emailId);
        List<CourseRegistory> active = new ArrayList<>();
        for (CourseRegistory reg : all) {
            if ("ENROLLED".equals(reg.getStatus())) {
                active.add(reg);
            }
        }
        return active;
    }

    public List<Course> getAvailableCoursesForStudent(String email) {
        updateExpiredEnrollmentsDaily();
        List<Course> allCourses = courseRepo.findAll();
        List<CourseRegistory> regs = courseRegistoryRepo.findByEmail(email);

        List<String> notAvailable = new ArrayList<>();
        for (CourseRegistory reg : regs) {
            if ("ENROLLED".equals(reg.getStatus())) {
                notAvailable.add(reg.getCourseName());
            }
        }

        List<Course> available = new ArrayList<>();
        for (Course c : allCourses) {
            if (!notAvailable.contains(c.getCourseName())) {
                available.add(c);
            }
        }
        return available;
    }

    public List<CourseRegistory> getPastCoursesByStudent(String emailId) {
        updateExpiredEnrollmentsDaily();
        List<CourseRegistory> all = courseRegistoryRepo.findByEmail(emailId);
        List<CourseRegistory> past = new ArrayList<>();
        for (CourseRegistory reg : all) {
            if ("COMPLETED".equals(reg.getStatus())) {
                past.add(reg);
            }
        }
        return past;
    }

    public List<CourseRegistory> getAllActiveEnrollments() {
        updateExpiredEnrollmentsDaily();
        List<CourseRegistory> all = courseRegistoryRepo.findByStatus("ENROLLED");
        return all; // only active
    }

    public void cancelEnrollment(String emailId, String courseName) {
        CourseRegistory reg = courseRegistoryRepo.findByEmailAndCourseName(emailId, courseName);
        if (reg != null) {
            courseRegistoryRepo.delete(reg);
        }
    }

    public CourseRegistory getEnrolledCourseByStudentAndCourse(String email, String courseName) {
        return courseRegistoryRepo.findByEmailAndCourseName(email, courseName);
    }
}
