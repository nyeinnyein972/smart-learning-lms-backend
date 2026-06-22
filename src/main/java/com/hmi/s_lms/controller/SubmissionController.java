package com.hmi.s_lms.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hmi.s_lms.entity.AssignmentSubmissionOverviewDTO;
import com.hmi.s_lms.entity.Submission;
import com.hmi.s_lms.service.SubmissionService;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {
	
	 private final SubmissionService submissionService;

	    public SubmissionController(SubmissionService submissionService) {
	        this.submissionService = submissionService;
	    }

	    @PostMapping("/submit")
		public ResponseEntity<Submission> submitAssignment(
				@RequestParam("assignmentId") Long assignmentId,
				@RequestParam("studentId") Long studentId,
				@RequestParam(value = "fileUrl", required = false) String fileUrl,
				@RequestParam(value = "file", required = false) MultipartFile file) {
			
			try {
				Submission savedSubmission = submissionService.submitAssignmentWithFile(assignmentId, studentId, fileUrl, file);
				return ResponseEntity.ok(savedSubmission);
			} catch (Exception e) {
				e.printStackTrace();
				return ResponseEntity.internalServerError().build();
			}
		}
	   
	    @GetMapping("/assignment/{assignmentId}")
	    public ResponseEntity<List<Submission>> getByAssignment(@PathVariable Long assignmentId) {
	        return ResponseEntity.ok(submissionService.getByAssignment(assignmentId));
	    }

	    @GetMapping("/student/{studentId}")
	    public ResponseEntity<List<Submission>> getByStudent(@PathVariable Long studentId) {
	        return ResponseEntity.ok(submissionService.getByStudent(studentId));
	    }
	    
	    @GetMapping("/assignment/{assignmentId}/overview")
	    public ResponseEntity<List<AssignmentSubmissionOverviewDTO>> getAssignmentOverview(
	            @PathVariable Long assignmentId) {

	        return ResponseEntity.ok(submissionService.getAssignmentOverview(assignmentId));
	    }

	    @PutMapping("/grade/{id}")
	    public ResponseEntity<Submission> grade(@PathVariable Long id,
	                                            @RequestParam Integer marks,
	                                            @RequestParam String feedback) {
	        return ResponseEntity.ok(submissionService.gradeSubmission(id, marks, feedback));
	    }
	    
	    @PutMapping("/update/{id}")
		public ResponseEntity<?> updateSubmission(
				@PathVariable("id") Long submissionId,
				@RequestParam(value = "fileUrl", required = false) String fileUrl,
				@RequestParam(value = "file", required = false) MultipartFile file) {
			try {
				Submission updatedSubmission = submissionService.updateSubmissionFile(submissionId, fileUrl, file);
				return ResponseEntity.ok(updatedSubmission);
			} catch (RuntimeException e) {
				return ResponseEntity.badRequest().body(e.getMessage());
			} catch (Exception e) {
				e.printStackTrace();
				return ResponseEntity.internalServerError().build();
			}
		}

	    @DeleteMapping("/delete/{id}")
	    public ResponseEntity<String> delete(@PathVariable Long id) {
	        submissionService.deleteSubmission(id);
	        return ResponseEntity.ok("Deleted");
	    }

}
