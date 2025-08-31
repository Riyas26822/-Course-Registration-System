package com.project.Course.Registration.System.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.project.Course.Registration.System.model.Admin;

public interface AdminRepo extends JpaRepository<Admin, Long> {
    Admin findByUsername(String username);
}
