package com.hmi.s_lms.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Answer;
import com.hmi.s_lms.repository.AnswerRepository;

@Service
public class AnswerServiceImpl implements AnswerService {
	
	private final AnswerRepository answerRepository;

	public AnswerServiceImpl(AnswerRepository answerRepository) {
		this.answerRepository = answerRepository;
	}

	@Override
	public Answer submitAnswer(Answer answer) {
		// TODO Auto-generated method stub
		return answerRepository.save(answer);
	}

	@Override
	public List<Answer> getByStudent(Long studentId) {
		// TODO Auto-generated method stub
		return answerRepository.findByStudentId(studentId);
	}

	@Override
	public void delete(Long id) {
		// TODO Auto-generated method stub
		answerRepository.deleteById(id);
	}

	@Override
	public List<Answer> getByAttempt(Long attemptId) {
		// TODO Auto-generated method stub
		return answerRepository.findByQuizAttemptId(attemptId);
	}

}
