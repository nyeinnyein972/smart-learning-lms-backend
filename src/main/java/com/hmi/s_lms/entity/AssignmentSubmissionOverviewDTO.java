package com.hmi.s_lms.entity;

import java.time.LocalDateTime;

public class AssignmentSubmissionOverviewDTO {
	
	private Long studentId;

    private String studentName;

    private Long submissionId;

    private String fileUrl;

    private Integer marks;

    private LocalDateTime submittedAt;

    private String status;
    
    private Integer totalMarks;
    
    private String assignmentTitle;
    
    private String feedback;
    
    private LocalDateTime gradedAt;

	public Long getStudentId() {
		return studentId;
	}

	public void setStudentId(Long studentId) {
		this.studentId = studentId;
	}

	public String getStudentName() {
		return studentName;
	}

	public void setStudentName(String studentName) {
		this.studentName = studentName;
	}

	public Long getSubmissionId() {
		return submissionId;
	}

	public void setSubmissionId(Long submissionId) {
		this.submissionId = submissionId;
	}

	public String getFileUrl() {
		return fileUrl;
	}

	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl;
	}

	public Integer getMarks() {
		return marks;
	}

	public void setMarks(Integer marks) {
		this.marks = marks;
	}

	public LocalDateTime getSubmittedAt() {
		return submittedAt;
	}

	public void setSubmittedAt(LocalDateTime submittedAt) {
		this.submittedAt = submittedAt;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Integer getTotalMarks() {
		return totalMarks;
	}

	public void setTotalMarks(Integer totalMarks) {
		this.totalMarks = totalMarks;
	}

	public String getAssignmentTitle() {
		return assignmentTitle;
	}

	public void setAssignmentTitle(String assignmentTitle) {
		this.assignmentTitle = assignmentTitle;
	}

	public String getFeedback() {
		return feedback;
	}

	public void setFeedback(String feedback) {
		this.feedback = feedback;
	}

	public LocalDateTime getGradedAt() {
		return gradedAt;
	}

	public void setGradedAt(LocalDateTime gradedAt) {
		this.gradedAt = gradedAt;
	}

	public AssignmentSubmissionOverviewDTO() {
	}


}
