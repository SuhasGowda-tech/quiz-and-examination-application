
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

    public Student registerStudent(Student student) {

        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email already registered!");
        }

        student.setPassword(
                passwordEncoder.encode(student.getPassword())
        );

        return studentRepository.save(student);
    }

    public Optional<Student> loginStudent(String email, String password) {

        Optional<Student> student =
                studentRepository.findByEmail(email.trim());

        if (student.isPresent() &&
                passwordEncoder.matches(
                        password,
                        student.get().getPassword())) {

            return student;
        }

        return Optional.empty();
    }
}
