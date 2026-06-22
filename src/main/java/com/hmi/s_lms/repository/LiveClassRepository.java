package com.hmi.s_lms.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hmi.s_lms.entity.LiveClass;

public interface LiveClassRepository extends JpaRepository<LiveClass, Long> {

	@Query("SELECT l FROM LiveClass l WHERE l.post.course.id IN :courseIds AND l.startTime >= :now ORDER BY l.startTime ASC")
	List<LiveClass> findUpcomingLiveClassesByCourseIds(@Param("courseIds") List<Long> courseIds, @Param("now") LocalDateTime now);
	
}
