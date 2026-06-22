package com.hmi.s_lms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hmi.s_lms.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

	@Query("SELECT q FROM Quiz q WHERE q.createdBy.id = :userId ORDER BY q.id DESC")
    List<Quiz> findQuizzesByUserId(@Param("userId") Long userId);
	
}
