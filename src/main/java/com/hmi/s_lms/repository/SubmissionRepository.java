package com.hmi.s_lms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hmi.s_lms.entity.Submission;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
	
	List<Submission> findByAssignmentId(Long assignmentId);
	
	List<Submission> findByStudentId(Long studentId);
	
	boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);

	Optional<Submission> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
	
	@Query("SELECT COUNT(s) FROM Submission s WHERE s.assignment.post.course.id IN :courseIds AND s.marks IS NULL")
	long countPendingGradingByCourseIds(@Param("courseIds") List<Long> courseIds);
	
}
