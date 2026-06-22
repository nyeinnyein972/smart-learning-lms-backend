package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Lesson;

public interface LessonService {
	
	Lesson createLesson(Lesson lesson);

    List<Lesson> getAllLessons();

    Optional<Lesson> getById(Long id);

    List<Lesson> getBySection(Long sectionId);

    Lesson updateLesson(Lesson lesson, Long id);

    void deleteLesson(Long id);

}
