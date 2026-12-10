
package com.quizapp.controller;

import com.quizapp.model.Quiz;
import com.quizapp.service.QuizService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class QuizController {

    private final QuizService quizService;

    // Constructor
    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    // Display quiz creation page
    @GetMapping("/admin/quiz")
    public String showQuizForm() {
        return "create-quiz";
    }

    // Save a new quiz
    @PostMapping("/admin/quiz")
    public String createQuiz(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam int duration,
            @RequestParam int totalMarks) {

        Quiz quiz = new Quiz(
                title, description, duration, totalMarks);

        quizService.createQuiz(quiz);

        return "redirect:/admin/quizzes";
    }

    // Display all quizzes
    @GetMapping("/admin/quizzes")
    public String showAllQuizzes(Model model) {
        model.addAttribute(
                "quizzes", quizService.getAllQuizzes());

        return "quiz-list";
    }
}
