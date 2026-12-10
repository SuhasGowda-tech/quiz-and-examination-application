
package com.quizapp.controller;

import com.quizapp.model.Question;
import com.quizapp.model.Quiz;
import com.quizapp.service.QuizService;
import com.quizapp.service.QuestionService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class StudentQuizController {

    private final QuizService quizService;
    private final QuestionService questionService;

    // Constructor
    public StudentQuizController(
            QuizService quizService,
            QuestionService questionService) {

        this.quizService = quizService;
        this.questionService = questionService;
    }

    // Display quiz questions
    @GetMapping("/student/quiz/{quizId}")
    public String startQuiz(
            @PathVariable Long quizId,
            HttpSession session,
            Model model) {

        if (session.getAttribute("studentId") == null) {
            return "redirect:/student-login";
        }

        var quiz = quizService.getQuizById(quizId);

        if (quiz.isEmpty()) {
            return "redirect:/student/quizzes";
        }

        model.addAttribute("quiz", quiz.get());

        model.addAttribute(
                "questions",
                questionService.getQuestionsByQuizId(quizId));

        return "student-quiz";
    }

    // Submit and evaluate answers
    @PostMapping("/student/quiz/{quizId}/submit")
    public String submitQuiz(
            @PathVariable Long quizId,
            @RequestParam Map<String, String> answers,
            HttpSession session,
            Model model) {

        if (session.getAttribute("studentId") == null) {
            return "redirect:/student-login";
        }

        var quiz = quizService.getQuizById(quizId);

        if (quiz.isEmpty()) {
            return "redirect:/student/quizzes";
        }

        List<Question> questions =
                questionService.getQuestionsByQuizId(quizId);

        int score = 0;

        for (Question question : questions) {

            String answer =
                    answers.get("question_" + question.getId());

            if (answer != null &&
                    answer.equalsIgnoreCase(
                            question.getCorrectAnswer())) {

                score += question.getMarks();
            }
        }

        model.addAttribute("score", score);
        model.addAttribute("totalQuestions", questions.size());
        model.addAttribute(
                "totalMarks", quiz.get().getTotalMarks());

        return "quiz-result";
    }

    // Display available quizzes to students
    @GetMapping("/student/quizzes")
    public String showStudentQuizzes(
            HttpSession session,
            Model model) {

        if (session.getAttribute("studentId") == null) {
            return "redirect:/student-login";
        }

        model.addAttribute(
                "quizzes", quizService.getAllQuizzes());

        return "student-quizzes";
    }
}
