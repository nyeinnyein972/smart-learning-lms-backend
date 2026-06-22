package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.hmi.s_lms.entity.AssignmentSubmissionOverviewDTO;
import com.hmi.s_lms.entity.Submission;

public interface SubmissionService {
	
	Submission submit(Submission submission);
	
	Submission submitAssignmentWithFile(Long assignmentId, Long studentId, String fileUrl, MultipartFile file);

    List<Submission> getAll();

    Optional<Submission> getById(Long id);

    List<Submission> getByAssignment(Long assignmentId);

    List<Submission> getByStudent(Long studentId);
    
    List<AssignmentSubmissionOverviewDTO> getAssignmentOverview(Long assignmentId);

    Submission gradeSubmission(Long id, Integer marks, String feedback);

    Submission updateSubmissionFile(Long submissionId, String fileUrl, MultipartFile file);
    
    void deleteSubmission(Long id);

}
