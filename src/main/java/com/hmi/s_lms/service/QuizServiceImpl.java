package com.hmi.s_lms.service;

import java.util.List;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hmi.s_lms.entity.Option;
import com.hmi.s_lms.entity.Question;
import com.hmi.s_lms.entity.Quiz;
import com.hmi.s_lms.repository.QuizRepository;

@Service
public class QuizServiceImpl implements QuizService {
	
	private final QuizRepository quizRepository;

    public QuizServiceImpl(QuizRepository quizRepository) {
        this.quizRepository = quizRepository;
    }

	@Override
	@Transactional
	public Quiz create(Quiz quiz) {
	    if (quiz.getQuestions() != null) {
	        for (Question question : quiz.getQuestions()) {
	            question.setQuiz(quiz);
	            
	            if (question.getOptions() != null) {
	                for (Option option : question.getOptions()) {
	                    option.setQuestion(question);
	                }
	            }
	        }
	    }
	    return quizRepository.save(quiz);
	}

	@Override
	public List<Quiz> getAll() {
		// TODO Auto-generated method stub
		return quizRepository.findAll();
	}
	
	@Override
    public List<Quiz> getByUserId(Long userId) {
        return quizRepository.findQuizzesByUserId(userId);
    }

	@Override
	public Optional<Quiz> getById(Long id) {
		// TODO Auto-generated method stub
		return quizRepository.findById(id);
	}

	@Override
	@Transactional
	public Quiz update(Quiz quiz, Long id) {

		Quiz oldQuiz = quizRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Quiz not found"));

	    oldQuiz.setTitle(quiz.getTitle());
	    oldQuiz.setDuration(quiz.getDuration());
	    oldQuiz.setTotalMarks(quiz.getTotalMarks());

	    oldQuiz.getQuestions().clear();

	    if (quiz.getQuestions() != null) {
	        for (Question newQuestion : quiz.getQuestions()) {
	            newQuestion.setQuiz(oldQuiz);
	            
	            if (newQuestion.getOptions() != null) {
	                for (Option newOption : newQuestion.getOptions()) {
	                    newOption.setQuestion(newQuestion);
	                }
	            }
	            oldQuiz.getQuestions().add(newQuestion);
	        }
	    }
	    return quizRepository.save(oldQuiz);
	}

	@Override
	public void delete(Long id) {
		// TODO Auto-generated method stub
		quizRepository.deleteById(id);
	}


}
