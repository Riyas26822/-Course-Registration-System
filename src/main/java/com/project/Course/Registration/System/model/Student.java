package com.project.Course.Registration.System.model;

import jakarta.persistence.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true)
    private String email;

    @Column(nullable=false)
    private String name;

    private String dob;
    private String degree;
    private String passedOutYear;

    @Column(nullable=false)
    private String password;

    private String profilePhoto;

    // ✅ New field
    @Column(length = 15)
    private String phone;
}
