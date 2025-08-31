package com.project.Course.Registration.System.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.Course.Registration.System.model.Admin;
import com.project.Course.Registration.System.repository.AdminRepo;

@Service
public class AdminService {

    @Autowired
    private AdminRepo adminRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Admin findByUsername(String username) {
        return adminRepo.findByUsername(username);
    }

    public boolean validateAdmin(String username, String password) {
        Admin admin = adminRepo.findByUsername(username);
        if (admin != null) {
            System.out.println("👉 Plain: " + password);
            System.out.println("👉 Encoded in DB: " + admin.getPassword());
            System.out.println("👉 Matches? " + passwordEncoder.matches(password, admin.getPassword()));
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
}