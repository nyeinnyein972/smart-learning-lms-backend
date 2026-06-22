package com.hmi.s_lms.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hmi.s_lms.entity.QuizAttempt;
import com.hmi.s_lms.entity.QuizResultDetailDTO;
import com.hmi.s_lms.entity.Result;
import com.hmi.s_lms.service.QuizAttemptService;

@RestController
@RequestMapping("/api/quiz-attempts")
public class QuizAttemptController {

    private final QuizAttemptService service;

    public QuizAttemptController(QuizAttemptService service) {
        this.service = service;
    }

    @PostMapping("/start")
    public ResponseEntity<QuizAttempt> start(
            @RequestParam Long quizId,
            @RequestParam Long studentId) {

        return ResponseEntity.ok(service.startQuiz(quizId, studentId));
    }

    @PostMapping("/submit")
    public ResponseEntity<Result> submit(@RequestParam Long attemptId) {
        return ResponseEntity.ok(service.submitQuiz(attemptId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<QuizAttempt>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.getByStudent(studentId));
    }

    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<QuizAttempt>> getByQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(service.getByQuiz(quizId));
    }
    
    @GetMapping("/{attemptId}/review")
    public ResponseEntity<QuizAttempt> getQuizReviewData(@PathVariable Long attemptId) {
        QuizAttempt reviewData = service.getById(attemptId)
                .orElseThrow(() -> new RuntimeException("Quiz attempt log not found with ID: " + attemptId));
        return ResponseEntity.ok(reviewData);
    }
    
    @GetMapping("/results/{quizId}")
    public ResponseEntity<List<QuizResultDetailDTO>> getQuizResultsByQuizId(@PathVariable Long quizId) {
        return ResponseEntity.ok(service.getQuizResultsByQuizId(quizId));
    }
    
}