package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Question;

public interface QuestionService {
	
	Question create(Question question);

    List<Question> getByQuiz(Long quizId);

    Optional<Question> getById(Long id);

    Question update(Question question, Long id);

    void delete(Long id);

}
