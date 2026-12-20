
package com.quizapp.controller;

import com.quizapp.model.Question;
import com.quizapp.model.Quiz;
import com.quizapp.model.Student;
import com.quizapp.model.QuizAttempt;

import com.quizapp.service.QuizService;
import com.quizapp.service.QuestionService;
import com.quizapp.service.StudentService;
import com.quizapp.service.QuizAttemptService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class StudentQuizController {

    private final QuizService quizService;
    private final QuestionService questionService;
    private final StudentService studentService;
    private final QuizAttemptService quizAttemptService;

    public StudentQuizController(
            QuizService quizService,
            QuestionService questionService,
            StudentService studentService,
            QuizAttemptService quizAttemptService) {

        this.quizService = quizService;
        this.questionService = questionService;
        this.studentService = studentService;
        this.quizAttemptService = quizAttemptService;
    }

    // Display quiz questions
    @GetMapping("/student/quiz/{quizId}")
    public String startQuiz(
            @PathVariable("quizId") Long quizId,
            HttpSession session,
            Model model) {

        if (session.getAttribute("studentId") == null) {
            return "redirect:/student-login";
        }

        Optional<Quiz> quizOptional = quizService.getQuizById(quizId);

        if (quizOptional.isEmpty()) {
            return "redirect:/student/quizzes";
        }

        model.addAttribute("quiz", quizOptional.get());

        List<Question> questions =
                questionService.getQuestionsByQuizId(quizId);

        model.addAttribute("questions", questions);

        return "student-quiz";
    }

    // Submit quiz and save result
    @PostMapping("/student/quiz/{quizId}/submit")
    public String submitQuiz(
            @PathVariable("quizId") Long quizId,
            @RequestParam Map<String, String> answers,
            HttpSession session,
            Model model) {

        Object studentIdObject = session.getAttribute("studentId");

        if (studentIdObject == null) {
            return "redirect:/student-login";
        }

        Optional<Quiz> quizOptional = quizService.getQuizById(quizId);

        if (quizOptional.isEmpty()) {
            return "redirect:/student/quizzes";
        }

        Long studentId;

        try {
            studentId = Long.valueOf(studentIdObject.toString());
        } catch (NumberFormatException exception) {
            session.invalidate();
            return "redirect:/student-login";
        }

        Optional<Student> studentOptional =
                studentService.getStudentById(studentId);

        if (studentOptional.isEmpty()) {
            session.invalidate();
            return "redirect:/student-login";
        }

        Quiz quiz = quizOptional.get();

        List<Question> questions =
                questionService.getQuestionsByQuizId(quizId);

        int score = 0;

        for (Question question : questions) {

            String answer = answers.get("question_" + question.getId());

            if (answer != null
                    && question.getCorrectAnswer() != null
                    && answer.trim().equalsIgnoreCase(
                    question.getCorrectAnswer().trim())) {

                score += question.getMarks();
            }
        }

        // Save the student's quiz attempt
        QuizAttempt attempt = new QuizAttempt(
                studentOptional.get(),
                quiz,
                score,
                quiz.getTotalMarks()
        );

        quizAttemptService.saveAttempt(attempt);

        // Display quiz result
        model.addAttribute("score", score);
        model.addAttribute("totalQuestions", questions.size());
        model.addAttribute("totalMarks", quiz.getTotalMarks());
        model.addAttribute("quiz", quiz);

        return "quiz-result";
    }

    // Display available quizzes
    @GetMapping("/student/quizzes")
    public String showStudentQuizzes(
            HttpSession session,
            Model model) {

        if (session.getAttribute("studentId") == null) {
            return "redirect:/student-login";
        }

        model.addAttribute("quizzes", quizService.getAllQuizzes());

        return "student-quizzes";
    }
}
