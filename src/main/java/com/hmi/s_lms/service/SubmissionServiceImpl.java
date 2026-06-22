package com.hmi.s_lms.service;

import java.io.File;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hmi.s_lms.entity.Assignment;
import com.hmi.s_lms.entity.AssignmentSubmissionOverviewDTO;
import com.hmi.s_lms.entity.Enrollment;
import com.hmi.s_lms.entity.EnrollmentStatus;
import com.hmi.s_lms.entity.Notification;
import com.hmi.s_lms.entity.Submission;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.AssignmentRepository;
import com.hmi.s_lms.repository.EnrollmentRepository;
import com.hmi.s_lms.repository.SubmissionRepository;

@Service
public class SubmissionServiceImpl implements SubmissionService {
	
	private final SubmissionRepository submissionRepository;
	private final AssignmentRepository assignmentRepository;
	private final NotificationService notificationService;
	private final EnrollmentRepository enrollmentRepository;

	public SubmissionServiceImpl(
	        SubmissionRepository submissionRepository,
	        AssignmentRepository assignmentRepository,
	        NotificationService notificationService,
	        EnrollmentRepository enrollmentRepository) {

	    this.submissionRepository = submissionRepository;
	    this.assignmentRepository = assignmentRepository;
	    this.notificationService = notificationService;
	    this.enrollmentRepository = enrollmentRepository;
	}

	@Override
	public Submission submit(Submission submission) {
		// TODO Auto-generated method stub
		return submissionRepository.save(submission);
	}
	
	public Submission submitAssignmentWithFile(Long assignmentId, Long studentId, String fileUrl, MultipartFile file) {
		Assignment assignment = assignmentRepository.findById(assignmentId)
				.orElseThrow(() -> new RuntimeException("Assignment not found"));
		
		if (assignment.getDeadline() != null) {
			if (LocalDateTime.now().isAfter(assignment.getDeadline())) {
				throw new RuntimeException("Cannot submit assignment. The deadline has passed!");
			}
		}
		
		Submission submission = new Submission();
		submission.setAssignment(assignment);
		
		User student = new User();
		student.setId(studentId);
		submission.setStudent(student);
		
		submission.setSubmittedAt(LocalDateTime.now());

		if (file != null && !file.isEmpty()) {
			try {
				String originalFileName = file.getOriginalFilename();
				String fileName = System.currentTimeMillis() + "_" + originalFileName;

				String projectPath = System.getProperty("user.dir");
				String uploadDir = projectPath + File.separator + "src" + File.separator + "main" + 
								   File.separator + "resources" + File.separator + "static" + File.separator + "uploads";

				File folder = new File(uploadDir);
				if (!folder.exists()) {
					folder.mkdirs();
				}

				Path targetPath = Paths.get(uploadDir).resolve(fileName);
				Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

				submission.setFileUrl("/uploads/" + fileName);

			} catch (IOException e) {
				e.printStackTrace();
				throw new RuntimeException("Assignment file upload failed due to I/O error: " + e.getMessage());
			}
		} 
		else if (fileUrl != null && !fileUrl.isEmpty()) {
			submission.setFileUrl(fileUrl);
		} else {
			throw new RuntimeException("No file or link provided for the submission");
		}

		return submissionRepository.save(submission);
	}

	@Override
	public List<Submission> getAll() {
		// TODO Auto-generated method stub
		return submissionRepository.findAll();
	}

	@Override
	public Optional<Submission> getById(Long id) {
		// TODO Auto-generated method stub
		return submissionRepository.findById(id);
	}

	@Override
	public List<Submission> getByAssignment(Long assignmentId) {
		// TODO Auto-generated method stub
		return submissionRepository.findByAssignmentId(assignmentId);
	}

	@Override
	public List<Submission> getByStudent(Long studentId) {
		// TODO Auto-generated method stub
		return submissionRepository.findByStudentId(studentId);
	}

	@Override
	public Submission gradeSubmission(Long id, Integer marks, String feedback) {
		// TODO Auto-generated method stub
		Submission sub = submissionRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Submission not found"));

	    Assignment assignment = sub.getAssignment();

	    if (marks == null) {
	        throw new RuntimeException("Marks is required");
	    }

	    if (marks < 0) {
	        throw new RuntimeException("Marks cannot be negative");
	    }

	    if (assignment != null &&
	            assignment.getTotalMarks() != null &&
	            marks > assignment.getTotalMarks()) {

	        throw new RuntimeException(
	                "Marks cannot exceed total marks (" +
	                        assignment.getTotalMarks() + ")");
	    }
	    
        sub.setMarks(marks);
        sub.setFeedback(feedback);
        sub.setGradedAt(LocalDateTime.now());
        Submission savedSubmission = submissionRepository.save(sub);

        if (savedSubmission.getStudent() != null) {
            Notification noti = new Notification();
            noti.setUser(savedSubmission.getStudent());
            noti.setTitle("Assignment Graded 🎯");
            noti.setMessage(
                    "Your assignment has been graded. Marks: "
                            + marks
                            + "/"
                            + assignment.getTotalMarks()
            );
            noti.setIsRead(false);
            noti.setCreatedAt(LocalDateTime.now());
            
            notificationService.create(noti);
        }

        return savedSubmission;
    }

	@Override
	public void deleteSubmission(Long id) {
		// TODO Auto-generated method stub
		submissionRepository.deleteById(id);
	}

	@Override
	public Submission updateSubmissionFile(Long submissionId, String fileUrl, MultipartFile file) {
		// TODO Auto-generated method stub
		Submission oldSubmission = submissionRepository.findById(submissionId)
	            .orElseThrow(() -> new RuntimeException("Submission not found"));

	    if (oldSubmission.getMarks() != null) {
	        throw new RuntimeException("Cannot update assignment. It has already been graded.");
	    }

	    if (oldSubmission.getAssignment() != null && oldSubmission.getAssignment().getDeadline() != null) {
	        if (LocalDateTime.now().isAfter(oldSubmission.getAssignment().getDeadline())) {
	            throw new RuntimeException("Cannot update assignment. The deadline has passed!");
	        }
	    }

	    if (file != null && !file.isEmpty()) {
	        try {
	            String originalFileName = file.getOriginalFilename();
	            String fileName = System.currentTimeMillis() + "_" + originalFileName;

	            String projectPath = System.getProperty("user.dir");
	            String uploadDir = projectPath + File.separator + "src" + File.separator + "main" + 
	                               File.separator + "resources" + File.separator + "static" + File.separator + "uploads";

	            File folder = new File(uploadDir);
	            if (!folder.exists()) {
	                folder.mkdirs();
	            }

	            Path targetPath = Paths.get(uploadDir).resolve(fileName);
	            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

	            oldSubmission.setFileUrl("/uploads/" + fileName);
	        } catch (IOException e) {
	            e.printStackTrace();
	            throw new RuntimeException("File update failed: " + e.getMessage());
	        }
	    } else if (fileUrl != null && !fileUrl.isEmpty()) {
	        oldSubmission.setFileUrl(fileUrl);
	    }

	    oldSubmission.setSubmittedAt(LocalDateTime.now());
	    return submissionRepository.save(oldSubmission);
	}

	
	@Override
	public List<AssignmentSubmissionOverviewDTO> getAssignmentOverview(Long assignmentId) {

	    Assignment assignment = assignmentRepository
	            .findById(assignmentId)
	            .orElseThrow(() ->
	                    new RuntimeException("Assignment not found"));

	    Long courseId =
	            assignment.getPost()
	                    .getCourse()
	                    .getId();

	    List<Enrollment> enrollments =
	            enrollmentRepository
	                    .findByCourseIdAndStatus(
	                            courseId,
	                            EnrollmentStatus.Approved
	                    );

	    List<AssignmentSubmissionOverviewDTO> result =
	            new ArrayList<>();

	    for (Enrollment enrollment : enrollments) {

	        User student = enrollment.getStudent();

	        Optional<Submission> submissionOpt =
	                submissionRepository
	                        .findByAssignmentIdAndStudentId(
	                                assignmentId,
	                                student.getId()
	                        );

	        AssignmentSubmissionOverviewDTO dto =
	                new AssignmentSubmissionOverviewDTO();

	        dto.setStudentId(student.getId());
	        dto.setStudentName(student.getName());
	        dto.setAssignmentTitle(assignment.getTitle());
	        dto.setTotalMarks(assignment.getTotalMarks());

	        if (submissionOpt.isEmpty()) {

	            dto.setStatus("Not Submitted");

	            result.add(dto);
	            continue;
	        }

	        Submission submission = submissionOpt.get();

	        dto.setSubmissionId(submission.getId());
	        dto.setFileUrl(submission.getFileUrl());
	        dto.setMarks(submission.getMarks());
	        dto.setSubmittedAt(submission.getSubmittedAt());
	        dto.setGradedAt(submission.getGradedAt());
	        dto.setFeedback(submission.getFeedback());

	        dto.setStatus(
	                submission.getMarks() == null
	                        ? "Submitted"
	                        : "Graded"
	        );

	        result.add(dto);
	    }

	    return result;
	}
	
}
