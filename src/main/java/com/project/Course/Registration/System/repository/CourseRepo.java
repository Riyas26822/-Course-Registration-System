package com.project.Course.Registration.System.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.Course.Registration.System.model.Course;

public interface CourseRepo extends JpaRepository<Course, Long>{

	 Course findByCourseName(String courseName);
}
