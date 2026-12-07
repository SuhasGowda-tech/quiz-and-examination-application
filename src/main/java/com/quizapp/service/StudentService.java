
package com.quizapp.service;

import com.quizapp.model.Student;
import com.quizapp.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Student Registration
    public Student registerStudent(Student student) {

        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email already registered!");
        }

        String encodedPassword =
                passwordEncoder.encode(student.getPassword());

        student.setPassword(encodedPassword);

        return studentRepository.save(student);
    }

    // Student Login
    public Optional<Student> loginStudent(String email, String password) {

        Optional<Student> student =
                studentRepository.findByEmail(email);

        if (student.isPresent() &&
                passwordEncoder.matches(
                        password,
                        student.get().getPassword())) {

            return student;
        }

        return Optional.empty();
    }
}
