package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Question;
import com.hmi.s_lms.repository.QuestionRepository;

@Service
public class QuestionServiceImpl implements QuestionService {
	
	private final QuestionRepository questionRepository;

    public QuestionServiceImpl(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

	@Override
	public Question create(Question question) {
		// TODO Auto-generated method stub
		return questionRepository.save(question);
	}

	@Override
	public List<Question> getByQuiz(Long quizId) {
		// TODO Auto-generated method stub
		return questionRepository.findByQuizId(quizId);
	}

	@Override
	public Optional<Question> getById(Long id) {
		// TODO Auto-generated method stub
		return questionRepository.findById(id);
	}

	@Override
	public Question update(Question question, Long id) {
		// TODO Auto-generated method stub
		Question old = questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        old.setQuestionText(question.getQuestionText());
        old.setQuestionType(question.getQuestionType());
        old.setQuiz(question.getQuiz());
		return questionRepository.save(old);
	}

	@Override
	public void delete(Long id) {
		// TODO Auto-generated method stub
		questionRepository.deleteById(id);
	}

}
