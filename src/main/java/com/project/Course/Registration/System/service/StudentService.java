package com.project.Course.Registration.System.service;

import com.project.Course.Registration.System.model.Student;
import com.project.Course.Registration.System.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public boolean registerStudent(Student student) {
        if (studentRepository.findByEmail(student.getEmail()) != null) {
            return false;
        }
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        studentRepository.save(student);
        return true;
    }

    public Student loginStudent(String name, String password) {
        Student existing = studentRepository.findByName(name);
        if (existing != null && passwordEncoder.matches(password, existing.getPassword())) {
            return existing;
        }
        return null;
    }

    public Student findByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    public void save(Student student) {
        studentRepository.save(student);
    }

    public Student getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }
}
