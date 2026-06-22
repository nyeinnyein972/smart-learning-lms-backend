package com.hmi.s_lms.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.AttemptStatus;
import com.hmi.s_lms.entity.Notification;
import com.hmi.s_lms.entity.Quiz;
import com.hmi.s_lms.entity.QuizAttempt;
import com.hmi.s_lms.entity.QuizResultDetailDTO;
import com.hmi.s_lms.entity.Result;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.QuizAttemptRepository;
import com.hmi.s_lms.repository.QuizRepository;
import com.hmi.s_lms.repository.ResultRepository;
import com.hmi.s_lms.repository.UserRepository;

@Service
public class QuizAttemptServiceImpl implements QuizAttemptService {
	
	private final QuizAttemptRepository attemptRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final QuizGradingService quizGradingService;
    private final NotificationService notificationService;
    private final ResultRepository resultRepository;

	public QuizAttemptServiceImpl(QuizAttemptRepository attemptRepository, QuizRepository quizRepository,
			UserRepository userRepository, QuizGradingService quizGradingService,
			NotificationService notificationService, ResultRepository resultRepository) {
		super();
		this.attemptRepository = attemptRepository;
		this.quizRepository = quizRepository;
		this.userRepository = userRepository;
		this.quizGradingService = quizGradingService;
		this.notificationService = notificationService;
		this.resultRepository = resultRepository;
	}

	@Override
	public QuizAttempt startQuiz(Long quizId, Long studentId) {
		// TODO Auto-generated method stub
		Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Optional<QuizAttempt> existingAttempt = attemptRepository.findByQuizIdAndStudentIdAndStatus(quizId, studentId, AttemptStatus.STARTED);
        if (existingAttempt.isPresent()) {
            return existingAttempt.get();
        }
        
        QuizAttempt attempt = new QuizAttempt();

        attempt.setQuiz(quiz);
        attempt.setStudent(student);
        attempt.setStartTime(LocalDateTime.now());
        attempt.setEndTime(LocalDateTime.now().plusMinutes(quiz.getDuration()));
        attempt.setStatus(AttemptStatus.STARTED);

        return attemptRepository.save(attempt);
	}

	@Override
	public Result submitQuiz(Long attemptId) {
		QuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

		if (attempt.getStatus() == AttemptStatus.SUBMITTED || attempt.getStatus() == AttemptStatus.TIME_UP) {
            throw new RuntimeException("This attempt has already been submitted!");
        }

        String actionStatus = "";
        if (LocalDateTime.now().isAfter(attempt.getEndTime())) {
            attempt.setStatus(AttemptStatus.TIME_UP);
            actionStatus = "automatically submitted due to time out";
        } else {
            attempt.setStatus(AttemptStatus.SUBMITTED);
            actionStatus = "successfully submitted";
        }

        attemptRepository.save(attempt);

        Result result = quizGradingService.submitQuiz(
                attempt.getQuiz().getId(),
                attempt.getStudent().getId(),
                attempt.getId()
        );

        try {
            Quiz quiz = attempt.getQuiz();
            User student = attempt.getStudent();
            
            User teacher = (quiz.getCourse() != null) ? quiz.getCourse().getTeacher() : null;

            if (teacher != null) {
                Notification noti = new Notification();
                noti.setUser(teacher);      
                noti.setIsRead(false);       
                noti.setCreatedAt(LocalDateTime.now());
                
                noti.setTitle("New Quiz Submission Alert 🚨");
                
                String notiMessage = String.format("The student '%s' has %s the quiz '%s'. Score: %d/%d.", 
                        student.getName(), 
                        actionStatus, 
                        quiz.getTitle(), 
                        result.getScore(),
                        result.getTotalQuestions());
                
                noti.setMessage(notiMessage); 

                notificationService.create(noti);
            }
        } catch (Exception e) {
            System.err.println("🚨 Failed to send quiz notification to teacher: " + e.getMessage());
        }
        return result;
	}
	
	@Override
	public List<QuizAttempt> getByStudent(Long studentId) {
		// TODO Auto-generated method stub
		return attemptRepository.findByStudentId(studentId);
	}

	@Override
	public List<QuizAttempt> getByQuiz(Long quizId) {
		// TODO Auto-generated method stub
		return attemptRepository.findByQuizId(quizId);
	}

	@Override
	public Optional<QuizAttempt> getById(Long id) {
		// TODO Auto-generated method stub
		return attemptRepository.findById(id);
	}
	
	@Override
	public List<QuizResultDetailDTO> getQuizResultsByQuizId(Long quizId) {
		Sort sort = Sort.by(Sort.Direction.DESC, "score")
					.and(Sort.by(Sort.Direction.ASC, "attempt.startTime"));
	    
	    List<Result> results = resultRepository.findByQuizId(quizId, sort);
	    
	    List<QuizResultDetailDTO> dtoList = new java.util.ArrayList<>();

	    for (Result result : results) {
	        QuizResultDetailDTO dto = new QuizResultDetailDTO(
	            result.getAttempt() != null ? result.getAttempt().getId() : null,
	            result.getStudent().getId(),
	            result.getStudent().getName(),
	            result.getScore(),
	            result.getTotalQuestions(),
	            result.getAttempt() != null ? result.getAttempt().getStartTime() : null,
	            result.getAttempt() != null ? result.getAttempt().getEndTime() : null,
	            result.getAttempt() != null && result.getAttempt().getQuiz() != null ? result.getAttempt().getQuiz().getDuration() : 0
	        );
	        dtoList.add(dto);
	    }
	    
	    return dtoList;
	}
	
}
