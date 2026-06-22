package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Result;

public interface ResultService {
	
	Result save(Result result);

    List<Result> getAll();

    Optional<Result> getById(Long id);

    List<Result> getByStudent(Long studentId);

    List<Result> getByQuiz(Long quizId);

    Optional<Result> getByAttempt(Long attemptId);

    void delete(Long id);

}
