package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Quiz;

public interface QuizService {
	
	Quiz create(Quiz quiz);

    List<Quiz> getAll();
    
    Optional<Quiz> getById(Long id);
        
    List<Quiz> getByUserId(Long userId);

    Quiz update(Quiz quiz, Long id);

    void delete(Long id);

}
