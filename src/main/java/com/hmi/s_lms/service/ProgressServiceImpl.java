package com.hmi.s_lms.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Lesson;
import com.hmi.s_lms.entity.Progress;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.LessonRepository;
import com.hmi.s_lms.repository.ProgressRepository;
import com.hmi.s_lms.repository.UserRepository;

@Service
public class ProgressServiceImpl implements ProgressService {
	
	private final ProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;
    
	public ProgressServiceImpl(ProgressRepository progressRepository, UserRepository userRepository,
			LessonRepository lessonRepository) {
		super();
		this.progressRepository = progressRepository;
		this.userRepository = userRepository;
		this.lessonRepository = lessonRepository;
	}
	@Override
	public Progress markComplete(Long studentId, Long lessonId) {
		// TODO Auto-generated method stub
		Progress progress = progressRepository
                .findByStudentIdAndLessonId(studentId, lessonId)
                .orElse(new Progress());

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        progress.setStudent(student);
        progress.setLesson(lesson);
        progress.setCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());

        return progressRepository.save(progress);
	}
	@Override
	public List<Progress> getStudentProgress(Long studentId) {
		// TODO Auto-generated method stub
		return progressRepository.findByStudentId(studentId);
	}

}
