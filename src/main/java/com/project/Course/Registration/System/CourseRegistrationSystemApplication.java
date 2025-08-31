package com.project.Course.Registration.System;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class CourseRegistrationSystemApplication {

    public static void main(String[] args) {
    	
    	System.out.println(new BCryptPasswordEncoder().encode("admin231"));
       
        SpringApplication.run(CourseRegistrationSystemApplication.class, args);
    }
}
