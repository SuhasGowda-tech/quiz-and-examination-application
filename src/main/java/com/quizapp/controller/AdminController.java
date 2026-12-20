
package com.quizapp.controller;

import com.quizapp.service.AdminService;
import com.quizapp.service.StudentService;
import com.quizapp.service.QuizAttemptService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminController {

    private final AdminService adminService;
    private final StudentService studentService;
    private final QuizAttemptService quizAttemptService;

    public AdminController(
            AdminService adminService,
            StudentService studentService,
            QuizAttemptService quizAttemptService) {

        this.adminService = adminService;
        this.studentService = studentService;
        this.quizAttemptService = quizAttemptService;
    }

    @GetMapping("/admin-register")
    public String showAdminRegistration() {
        return "admin-register";
    }

    @PostMapping("/admin-register")
    public String registerAdmin(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String accessCode,
            Model model) {

        if (!password.equals(confirmPassword)) {
            model.addAttribute(
                    "error", "Passwords do not match!");
            return "admin-register";
        }

        try {
            adminService.registerAdmin(
                    username, email, password, accessCode);

            return "redirect:/admin-login?registered";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "admin-register";
        }
    }

    @GetMapping("/admin-login")
    public String showAdminLogin() {
        return "admin-login";
    }

    @PostMapping("/admin-login")
    public String loginAdmin(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        var admin = adminService.loginAdmin(email, password);

        if (admin.isPresent()) {

            session.setAttribute(
                    "adminId", admin.get().getId());

            session.setAttribute(
                    "adminName", admin.get().getUsername());

            return "redirect:/admin-dashboard";
        }

        model.addAttribute(
                "error", "Invalid admin email or password!");

        return "admin-login";
    }

    @GetMapping("/admin-dashboard")
    public String showAdminDashboard(
            HttpSession session,
            Model model) {

        if (session.getAttribute("adminId") == null) {
            return "redirect:/admin-login";
        }

        model.addAttribute(
                "adminName", session.getAttribute("adminName"));

        model.addAttribute(
                "studentCount", studentService.getStudentCount());

        return "admin-dashboard";
    }

    @GetMapping("/create-quiz")
    public String showCreateQuiz(HttpSession session) {

        if (session.getAttribute("adminId") == null) {
            return "redirect:/admin-login";
        }

        return "redirect:/admin/quiz";
    }

    // Student results page
    @GetMapping("/admin/results")
    public String showStudentResults(
            HttpSession session,
            Model model) {

        if (session.getAttribute("adminId") == null) {
            return "redirect:/admin-login";
        }

        model.addAttribute(
                "attempts", quizAttemptService.getAllAttempts());

        return "admin-results";
    }

    // Student management page
    @GetMapping("/admin/students")
    public String showStudents(
            HttpSession session,
            Model model) {

        if (session.getAttribute("adminId") == null) {
            return "redirect:/admin-login";
        }

        model.addAttribute(
                "students", studentService.getAllStudents());

        model.addAttribute(
                "studentCount", studentService.getStudentCount());

        return "admin-students";
    }

    @GetMapping("/admin-logout")
    public String logoutAdmin(HttpSession session) {
        session.invalidate();
        return "redirect:/admin-login";
    }
}
