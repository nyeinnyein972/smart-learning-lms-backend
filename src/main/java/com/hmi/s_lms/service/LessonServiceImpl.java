package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Lesson;
import com.hmi.s_lms.repository.LessonRepository;

@Service
public class LessonServiceImpl implements LessonService {
	
	private final LessonRepository lessonRepository;

    public LessonServiceImpl(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

	@Override
	public Lesson createLesson(Lesson lesson) {
		// TODO Auto-generated method stub
		return lessonRepository.save(lesson);
	}

	@Override
	public List<Lesson> getAllLessons() {
		// TODO Auto-generated method stub
		return lessonRepository.findAll();
	}

	@Override
	public Optional<Lesson> getById(Long id) {
		// TODO Auto-generated method stub
		return lessonRepository.findById(id);
	}

	@Override
	public List<Lesson> getBySection(Long sectionId) {
		// TODO Auto-generated method stub
		return lessonRepository.findBySectionId(sectionId);
	}

	@Override
	public Lesson updateLesson(Lesson lesson, Long id) {
		// TODO Auto-generated method stub
		Lesson old = lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        old.setTitle(lesson.getTitle());
        old.setContent(lesson.getContent());
        old.setVideoUrl(lesson.getVideoUrl());
        old.setSection(lesson.getSection());

        return lessonRepository.save(old);
	}

	@Override
	public void deleteLesson(Long id) {
		// TODO Auto-generated method stub
		lessonRepository.deleteById(id);
	}

}
