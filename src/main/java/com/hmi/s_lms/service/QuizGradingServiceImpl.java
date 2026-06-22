package com.hmi.s_lms.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Answer;
import com.hmi.s_lms.entity.Option;
import com.hmi.s_lms.entity.Question;
import com.hmi.s_lms.entity.Quiz;
import com.hmi.s_lms.entity.QuizAttempt;
import com.hmi.s_lms.entity.Result;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.AnswerRepository;
import com.hmi.s_lms.repository.OptionRepository;
import com.hmi.s_lms.repository.QuestionRepository;
import com.hmi.s_lms.repository.QuizAttemptRepository;
import com.hmi.s_lms.repository.QuizRepository;
import com.hmi.s_lms.repository.ResultRepository;
import com.hmi.s_lms.repository.UserRepository;

@Service
public class QuizGradingServiceImpl implements QuizGradingService {
	
	private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final AnswerRepository answerRepository;
    private final ResultRepository resultRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public QuizGradingServiceImpl(QuestionRepository questionRepository, OptionRepository optionRepository,
			AnswerRepository answerRepository, ResultRepository resultRepository, QuizRepository quizRepository,
			UserRepository userRepository, QuizAttemptRepository quizAttemptRepository) {
		super();
		this.questionRepository = questionRepository;
		this.optionRepository = optionRepository;
		this.answerRepository = answerRepository;
		this.resultRepository = resultRepository;
		this.quizRepository = quizRepository;
		this.userRepository = userRepository;
		this.quizAttemptRepository = quizAttemptRepository;
	}

    @Override
	public Result submitQuiz(Long quizId, Long studentId, Long attemptId) {
		Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Quiz Attempt not found"));

        List<Question> questions = questionRepository.findByQuizId(quizId);
        
        int totalEarnedScore = 0;

        for (Question q : questions) {
            List<Option> options = optionRepository.findByQuestionId(q.getId());
            Option correct = options.stream()
                    .filter(o -> Boolean.TRUE.equals(o.getIsCorrect()))
                    .findFirst()
                    .orElse(null);

            Answer studentAnswer = answerRepository.findAll().stream()
                    .filter(a -> a.getQuestion().getId().equals(q.getId())
                            && a.getStudent().getId().equals(studentId)
                            && a.getQuizAttempt() != null 
                            && a.getQuizAttempt().getId().equals(attemptId))
                    .findFirst()
                    .orElse(null);

            if (correct != null && studentAnswer != null &&
                studentAnswer.getSelectedOption().getId().equals(correct.getId())) {
                
                int questionWeight = (q.getMarks() != null) ? q.getMarks() : 0;
                totalEarnedScore += questionWeight;
            }
        }

        Result result = new Result();
        result.setQuiz(quiz);
        result.setStudent(student);
        result.setScore(totalEarnedScore);
        result.setTotalQuestions(quiz.getTotalMarks()); 
        
        result.setAttempt(attempt);

        return resultRepository.save(result);
    }
    
}
