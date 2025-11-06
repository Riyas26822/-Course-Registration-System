package com.project.Course.Registration.System.repository;

import com.project.Course.Registration.System.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Student findByEmail(String email);
    Student findByName(String name); // ✅ add this
}
