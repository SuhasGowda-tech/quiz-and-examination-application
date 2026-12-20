
package com.quizapp.service;

import com.quizapp.model.QuizAttempt;
import com.quizapp.repository.QuizAttemptRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizAttemptService {

    private final QuizAttemptRepository quizAttemptRepository;

    public QuizAttemptService(
            QuizAttemptRepository quizAttemptRepository) {
        this.quizAttemptRepository = quizAttemptRepository;
    }

    // Save a student's quiz attempt
    public QuizAttempt saveAttempt(QuizAttempt attempt) {
        return quizAttemptRepository.save(attempt);
    }

    // Get all attempts for admin
    public List<QuizAttempt> getAllAttempts() {
        return quizAttemptRepository
                .findAllByOrderByAttemptedAtDesc();
    }

    // Get attempts of a particular student
    public List<QuizAttempt> getStudentAttempts(Long studentId) {
        return quizAttemptRepository
                .findByStudentIdOrderByAttemptedAtDesc(studentId);
    }

    // Get attempts for a particular quiz
    public List<QuizAttempt> getQuizAttempts(Long quizId) {
        return quizAttemptRepository
                .findByQuizIdOrderByAttemptedAtDesc(quizId);
    }
}
