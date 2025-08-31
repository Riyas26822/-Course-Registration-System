package com.project.Course.Registration.System.service;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.project.Course.Registration.System.model.Admin;
import com.project.Course.Registration.System.repository.AdminRepo;

@Component
public class AdminInitializer {

    @Autowired
    private AdminRepo adminRepo;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostConstruct
    public void initAdmin() {
        Admin existing = adminRepo.findByUsername("admin");
        if (existing == null) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123")); // hash password
            adminRepo.save(admin);
            System.out.println("✅ Default admin created: admin / admin123");
        }
    }
}
