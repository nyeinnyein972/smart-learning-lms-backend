package com.hmi.s_lms.service;

import java.util.List;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Result;
import com.hmi.s_lms.repository.ResultRepository;

@Service
public class ResultServiceImpl implements ResultService {
	
	private final ResultRepository resultRepository;

	public ResultServiceImpl(ResultRepository resultRepository) {
		super();
		this.resultRepository = resultRepository;
	}

	@Override
	public Result save(Result result) {
		// TODO Auto-generated method stub
		return resultRepository.save(result);
	}

	@Override
	public List<Result> getAll() {
		// TODO Auto-generated method stub
		return resultRepository.findAll();
	}

	@Override
	public Optional<Result> getById(Long id) {
		// TODO Auto-generated method stub
		return resultRepository.findById(id);
	}

	@Override
	public List<Result> getByStudent(Long studentId) {
		// TODO Auto-generated method stub
		return resultRepository.findByStudentId(studentId);
	}

	@Override
	public List<Result> getByQuiz(Long quizId) {
		// TODO Auto-generated method stub
		return resultRepository.findByQuizId(quizId);
	}

	@Override
	public Optional<Result> getByAttempt(Long attemptId) {
		// TODO Auto-generated method stub
		return resultRepository.findByAttemptId(attemptId);
	}

	@Override
	public void delete(Long id) {
		// TODO Auto-generated method stub
		resultRepository.deleteById(id);
	}

}
