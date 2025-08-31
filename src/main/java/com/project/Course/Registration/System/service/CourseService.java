package com.project.Course.Registration.System.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.Course.Registration.System.model.Course;
import com.project.Course.Registration.System.model.CourseRegistory;
import com.project.Course.Registration.System.repository.CourseRegistoryRepo;
import com.project.Course.Registration.System.repository.CourseRepo;

@Service
public class CourseService {

    @Autowired
    CourseRepo courseRepo;

    @Autowired
    CourseRegistoryRepo courseRegistoryRepo;

    public List<Course> availableCourses() {
        return courseRepo.findAll();
    }

    public List<CourseRegistory> enrolledCourses() {
        return courseRegistoryRepo.findAll();
    }

    public void enrollcourse(CourseRegistory courseRegistory) {
        courseRegistoryRepo.save(courseRegistory);
    }
    
    public List<CourseRegistory> getEnrolledCoursesByStudent(String emailId) {
        return courseRegistoryRepo.findByEmailId(emailId);
    }

    public void addCourse(Course course) {
        courseRepo.save(course);
    }

    public void deleteCourse(Long id) {
        courseRepo.deleteById(id);
    }

    public boolean updateCourse(Long id, Course updatedCourse) {
        Optional<Course> existing = courseRepo.findById(id);
        if (existing.isPresent()) {
            Course course = existing.get();
            course.setCourseName(updatedCourse.getCourseName());
            course.setTrainer(updatedCourse.getTrainer());
            course.setDurationInWeeks(updatedCourse.getDurationInWeeks());
            courseRepo.save(course);
            return true;
        }
        return false;
    }
    
    public void deleteEnrolledStudent(Integer id) {
        if (courseRegistoryRepo.existsById(id)) {
            courseRegistoryRepo.deleteById(id);
        } else {
            throw new RuntimeException("Enrolled student not found with ID: " + id);
        }
    }


}
