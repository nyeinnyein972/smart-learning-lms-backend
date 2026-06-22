package com.hmi.s_lms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hmi.s_lms.entity.Lesson;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
	
	List<Lesson> findBySectionId(Long sectionId);

}
