package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Enrollment;

import jakarta.annotation.Nullable;

public interface EnrollmentService {
	
	Enrollment enrollStudent(Enrollment enrollment);

    List<Enrollment> getAllEnrollments();

    Optional<Enrollment> getById(Long id);

    List<Enrollment> getByCourse(Long courseId);
    
    Enrollment approveEnrollment(Long id);

    List<Enrollment> getByBatch (Long batchId);

	@Nullable
	Object getByStudent(Long studentId);

	Enrollment rejectEnrollment(Long id);

    void deleteEnrollment(Long id);

}
