package com.hmi.s_lms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hmi.s_lms.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
	
	Course findByJoinCode(String joinCode);
	
	List<Course> findByOrganizationId(Long orgId);
	
	List<Course> findByBatchId(Long batchId);
    
    List<Course> findByTeacherId(Long teacherId);
	
	List<Course> findByOrganizationSlug(String slug);
	
	@Query("SELECT c FROM Course c WHERE c.teacher.email = :email AND c.organization.slug = :orgSlug")
	List<Course> findByTeacherEmailAndOrgSlug(@Param("email") String email, @Param("orgSlug") String orgSlug);
	
	Optional<Course> findByJoinCodeAndOrganizationId(String joinCode, Long orgId);

}
