
package com.quizapp.controller;

import com.quizapp.model.Student;
import com.quizapp.service.StudentService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Student Registration Page
    @GetMapping("/register")
    public String showRegistrationPage() {
        return "register";
    }

    // Register Student
    @PostMapping("/register")
    public String registerStudent(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match!");
            return "register";
        }

        try {
            Student student = new Student(name, email, password);

            studentService.registerStudent(student);

            model.addAttribute(
                    "message",
                    "Registration successful! Please login."
            );

            return "student-login";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    // Student Login Page
    @GetMapping("/student-login")
    public String showLoginPage() {
        return "student-login";
    }

    // Student Login
    @PostMapping("/student-login")
    public String loginStudent(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        var student = studentService.loginStudent(email, password);

        if (student.isPresent()) {

            session.setAttribute(
                    "studentId",
                    student.get().getId()
            );

            session.setAttribute(
                    "studentName",
                    student.get().getName()
            );

            return "redirect:/student-dashboard";
        }

        model.addAttribute(
                "error",
                "Invalid email or password!"
        );

        return "student-login";
    }

    // Student Dashboard
    @GetMapping("/student-dashboard")
    public String studentDashboard(
            HttpSession session,
            Model model) {

        if (session.getAttribute("studentId") == null) {
            return "redirect:/student-login";
        }

        model.addAttribute(
                "studentName",
                session.getAttribute("studentName")
        );

        return "student-dashboard";
    }

    // Student Logout
    @GetMapping("/student-logout")
    public String logoutStudent(HttpSession session) {

        session.invalidate();

        return "redirect:/student-login";
    }
}
