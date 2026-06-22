package com.hmi.s_lms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hmi.s_lms.entity.Result;

public interface ResultRepository extends JpaRepository<Result, Long> {
	
	Optional<Result> findByQuizIdAndStudentId(Long quizId, Long studentId);
	
	List<Result> findByStudentId(Long studentId);

    List<Result> findByQuizId(Long quizId);
    
    List<Result> findByQuizId(Long quizId, Sort sort);

    Optional<Result> findByAttemptId(Long attemptId);
    
    @Query("SELECT r FROM Result r JOIN FETCH r.attempt JOIN FETCH r.student WHERE r.quiz.id = :quizId")
    List<Result> findResultsByQuizId(@Param("quizId") Long quizId, Sort sort);

}
