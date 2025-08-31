package com.project.Course.Registration.System.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.project.Course.Registration.System.model.CourseRegistory;

public interface CourseRegistoryRepo extends JpaRepository<CourseRegistory, Integer> {
    List<CourseRegistory> findByEmailId(String emailId);
}
