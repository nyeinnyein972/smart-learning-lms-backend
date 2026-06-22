package com.hmi.s_lms.controller;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hmi.s_lms.entity.Result;
import com.hmi.s_lms.service.QuizGradingService;

@RestController
@RequestMapping("/api/quiz")
public class QuizGradingController {
	
	private final QuizGradingService quizGradingService;

	public QuizGradingController(QuizGradingService quizGradingService) {
		super();
		this.quizGradingService = quizGradingService;
	}
	
   @PostMapping("/submit")
      public ResponseEntity<Result> submitQuiz(
              @RequestParam Long quizId,
              @RequestParam Long studentId,
              @RequestParam Long attemptId) {

          return ResponseEntity.ok(quizGradingService.submitQuiz(quizId, studentId, attemptId));
    }

}
