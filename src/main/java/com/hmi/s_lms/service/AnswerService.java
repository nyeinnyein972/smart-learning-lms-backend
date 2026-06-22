package com.hmi.s_lms.service;

import java.util.List;

import com.hmi.s_lms.entity.Answer;

public interface AnswerService {
	
	Answer submitAnswer(Answer answer);

    List<Answer> getByStudent(Long studentId);
    
    List<Answer> getByAttempt(Long attemptId);

    void delete(Long id);

}
