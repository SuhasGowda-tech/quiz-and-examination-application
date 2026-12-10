

package com.quizapp.controller;

import com.quizapp.model.Question;
import com.quizapp.model.Quiz;
import com.quizapp.service.QuestionService;
import com.quizapp.service.QuizService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class QuestionController {

    private final QuestionService questionService;
    private final QuizService quizService;

    // Constructor
    public QuestionController(
            QuestionService questionService,
            QuizService quizService) {
        this.questionService = questionService;
        this.quizService = quizService;
    }

    // Display question form
    @GetMapping("/admin/questions/{quizId}")
    public String showQuestionForm(
            @PathVariable Long quizId,
            Model model) {

        var quiz = quizService.getQuizById(quizId);

        if (quiz.isEmpty()) {
            return "redirect:/admin/quizzes";
        }

        model.addAttribute("quiz", quiz.get());
        return "add-question";
    }

    // Save question
    @PostMapping("/admin/questions/{quizId}")
    public String addQuestion(
            @PathVariable Long quizId,
            @RequestParam String questionText,
            @RequestParam String optionA,
            @RequestParam String optionB,
            @RequestParam String optionC,
            @RequestParam String optionD,
            @RequestParam String correctAnswer,
            @RequestParam int marks) {

        var quizOptional = quizService.getQuizById(quizId);

        if (quizOptional.isEmpty()) {
            return "redirect:/admin/quizzes";
        }

        Quiz quiz = quizOptional.get();

        Question question = new Question(
                questionText,
                optionA,
                optionB,
                optionC,
                optionD,
                correctAnswer,
                marks,
                quiz
        );

        questionService.addQuestion(question);

        return "redirect:/admin/questions/" + quizId;
    }
}
