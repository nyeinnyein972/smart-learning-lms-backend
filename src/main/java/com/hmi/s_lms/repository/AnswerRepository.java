package com.hmi.s_lms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hmi.s_lms.entity.Answer;

public interface AnswerRepository extends JpaRepository<Answer, Long> {
	
	List<Answer> findByStudentId(Long studentId);
	
	List<Answer> findByQuizAttemptId(Long quizAttemptId);

}
