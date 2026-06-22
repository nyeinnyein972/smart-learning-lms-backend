package com.hmi.s_lms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hmi.s_lms.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {
	
	List<Question> findByQuizId(Long quizId);

}
