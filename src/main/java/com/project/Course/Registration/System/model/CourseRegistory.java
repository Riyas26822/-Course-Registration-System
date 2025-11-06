package com.project.Course.Registration.System.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class CourseRegistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String dob;
    private String email;
    private String emailId;
    private String degree;
    private String passedOutYear;
    private String password;
    private String courseName;
    private String phone;
    private LocalDate enrolledDate;
    private LocalDate expiryDate;
    
    @Column(name = "status")
    private String status;

}
