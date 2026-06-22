package com.hmi.s_lms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hmi.s_lms.entity.Post;

public interface PostRepository extends JpaRepository<Post, Long> {
	
	List<Post> findByCourseIdOrderByIdDesc(Long courseId);
	
	@Query("SELECT p FROM Post p WHERE p.course.organization.id = :orgId ORDER BY p.id DESC")
	List<Post> findByCourseOrganizationId(@Param("orgId") Long orgId);

	List<Post> findByCourseIdIn(List<Long> courseIds);
	
	@Query("SELECT p FROM Post p WHERE p.course.teacher.email = :email AND p.course.organization.slug = :orgSlug ORDER BY p.id DESC")
	List<Post> findPostsByTeacherEmailAndOrgSlug(@Param("email") String email, @Param("orgSlug") String orgSlug);
	
}
