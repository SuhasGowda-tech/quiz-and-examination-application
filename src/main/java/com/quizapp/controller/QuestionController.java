
package com.quizapp.controller;

import com.quizapp.model.Question;
import com.quizapp.service.QuestionService;
import com.quizapp.service.QuizService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class QuestionController {

    private final QuestionService questionService;
    private final QuizService quizService;

    public QuestionController(QuestionService questionService,
                              QuizService quizService) {
        this.questionService = questionService;
        this.quizService = quizService;
    }

    // Display Add Question page
    @GetMapping("/admin/quiz/{quizId}/questions/add")
    public String showAddQuestionPage(@PathVariable Long quizId,
                                      HttpSession session,
                                      Model model) {

        if (session.getAttribute("adminId") == null) {
            return "redirect:/admin-login";
        }

        var quiz = quizService.getQuizById(quizId);

        if (quiz.isEmpty()) {
            return "redirect:/admin/quizzes";
        }

        model.addAttribute("quiz", quiz.get());

        return "add-question";
    }

    // Save question
    @PostMapping("/admin/quiz/{quizId}/questions/add")
    public String addQuestion(@PathVariable Long quizId,
                              @RequestParam String questionText,
                              @RequestParam String optionA,
                              @RequestParam String optionB,
                              @RequestParam String optionC,
                              @RequestParam String optionD,
                              @RequestParam String correctAnswer,
                              @RequestParam int marks,
                              HttpSession session) {

        if (session.getAttribute("adminId") == null) {
            return "redirect:/admin-login";
        }

        Question question = new Question();

        question.setQuestionText(questionText);
        question.setOptionA(optionA);
        question.setOptionB(optionB);
        question.setOptionC(optionC);
        question.setOptionD(optionD);
        question.setCorrectAnswer(correctAnswer);
        question.setMarks(marks);

        questionService.addQuestion(quizId, question);

        return "redirect:/admin/quiz/" + quizId + "/questions";
    }

    // Display all questions of a quiz
    @GetMapping("/admin/quiz/{quizId}/questions")
    public String showQuestions(@PathVariable Long quizId,
                                HttpSession session,
                                Model model) {

        if (session.getAttribute("adminId") == null) {
            return "redirect:/admin-login";
        }

        var quiz = quizService.getQuizById(quizId);

        if (quiz.isEmpty()) {
            return "redirect:/admin/quizzes";
        }

        model.addAttribute("quiz", quiz.get());
        model.addAttribute("questions",
                questionService.getQuestionsByQuizId(quizId));

        return "question-list";
    }
}
