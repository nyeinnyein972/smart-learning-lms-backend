package com.hmi.s_lms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hmi.s_lms.entity.Material;

public interface MaterialRepository extends JpaRepository<Material, Long> {
	
	List<Material> findByLessonId(Long lessonId);

}
