package com.hmi.s_lms.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hmi.s_lms.entity.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

	@Query("SELECT a FROM Assignment a WHERE a.post.course.id IN :courseIds AND a.deadline >= :now ORDER BY a.deadline ASC")
	List<Assignment> findUpcomingAssignmentsByCourseIds(@Param("courseIds") List<Long> courseIds, @Param("now") LocalDateTime now);
	
}
