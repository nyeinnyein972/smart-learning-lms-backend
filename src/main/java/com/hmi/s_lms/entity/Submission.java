package com.hmi.s_lms.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "submissions")
public class Submission {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileUrl;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    private Integer marks;

    private LocalDateTime submittedAt;
    
    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

    @ManyToOne
    @JoinColumn(name = "assignment_id")
    private Assignment assignment;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private User student;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getFileUrl() {
		return fileUrl;
	}

	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl;
	}

	public String getFeedback() {
		return feedback;
	}

	public void setFeedback(String feedback) {
		this.feedback = feedback;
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

	public Assignment getAssignment() {
		return assignment;
	}

	public void setAssignment(Assignment assignment) {
		this.assignment = assignment;
	}

	public User getStudent() {
		return student;
	}

	public void setStudent(User student) {
		this.student = student;
	}

	public LocalDateTime getGradedAt() {
		return gradedAt;
	}

	public void setGradedAt(LocalDateTime gradedAt) {
		this.gradedAt = gradedAt;
	}

	public Submission() {
		super();
		this.submittedAt = LocalDateTime.now();
	}

	public Submission(Long id, String fileUrl, String feedback, Integer marks, LocalDateTime submittedAt,
			Assignment assignment, User student) {
		super();
		this.id = id;
		this.fileUrl = fileUrl;
		this.feedback = feedback;
		this.marks = marks;
		this.submittedAt = submittedAt;
		this.assignment = assignment;
		this.student = student;
	}

	public Submission(String fileUrl, String feedback, Integer marks, LocalDateTime submittedAt, Assignment assignment,
			User student) {
		super();
		this.fileUrl = fileUrl;
		this.feedback = feedback;
		this.marks = marks;
		this.submittedAt = submittedAt;
		this.assignment = assignment;
		this.student = student;
	}
    

}
