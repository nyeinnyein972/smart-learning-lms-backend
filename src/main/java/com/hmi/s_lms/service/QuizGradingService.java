package com.hmi.s_lms.service;

import com.hmi.s_lms.entity.Result;

public interface QuizGradingService {
	
	Result submitQuiz(Long quizId, Long studentId, Long attemptId);

}
