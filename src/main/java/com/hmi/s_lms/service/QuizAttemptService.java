package com.hmi.s_lms.service;

import java.util.List;

import java.util.Optional;

import com.hmi.s_lms.entity.QuizAttempt;
import com.hmi.s_lms.entity.QuizResultDetailDTO;
import com.hmi.s_lms.entity.Result;

public interface QuizAttemptService {
	
	QuizAttempt startQuiz(Long quizId, Long studentId);

    Result submitQuiz(Long attemptId);

    List<QuizAttempt> getByStudent(Long studentId);

    List<QuizAttempt> getByQuiz(Long quizId);

    Optional<QuizAttempt> getById(Long id);
    
    List<QuizResultDetailDTO> getQuizResultsByQuizId(Long quizId);

}
