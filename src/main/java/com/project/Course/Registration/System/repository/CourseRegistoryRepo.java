package com.project.Course.Registration.System.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.Course.Registration.System.model.CourseRegistory;

public interface CourseRegistoryRepo extends JpaRepository<CourseRegistory, Long> {

    List<CourseRegistory> findByEmail(String email);

    CourseRegistory findByEmailAndCourseName(String email, String courseName);
    
    List<CourseRegistory> findByStatus(String status);
    
}
