package com.hmi.s_lms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hmi.s_lms.entity.Progress;

public interface ProgressRepository extends JpaRepository<Progress, Long> {
	
	Optional<Progress> findByStudentIdAndLessonId(Long studentId, Long lessonId);

    List<Progress> findByStudentId(Long studentId);

}
