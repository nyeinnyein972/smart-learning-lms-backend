package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Course;

public interface CourseService {
	
	Course createCourse(Course course);
	
	Course createCourse(Course course, String orgSlug);

    List<Course> getAllCourses();
    
    List<Course> getAllCourses(String orgSlug);
    
    List<Course> findByOrganizationId(Long orgId);
    
    List<Course> getCoursesByOrganizationSlug(String slug);

    Optional<Course> getCourseById(Long id);

    Course updateCourse(Course course, Long id);

    void deleteCourse(Long id);

    Course getCourseByJoinCode(String joinCode);
    
    Optional<Course> getCourseByJoinCodeAndOrgId(String joinCode, Long orgId);

    List<Course> getCoursesByTeacherEmailAndOrgSlug(String teacherEmail, String orgSlug);
    
    List<Course> findByBatchId(Long batchId);

}
