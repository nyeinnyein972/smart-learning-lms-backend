package com.hmi.s_lms.entity;

import java.time.LocalDateTime;

public class QuizResultDetailDTO {
	
	private Long attemptId;
    private Long studentId;
    private String studentName;
    private Integer score;
    private Integer totalQuestions;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer quizDuration;
    
	public Long getAttemptId() {
		return attemptId;
	}
	public void setAttemptId(Long attemptId) {
		this.attemptId = attemptId;
	}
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
	public Integer getScore() {
		return score;
	}
	public void setScore(Integer score) {
		this.score = score;
	}
	public Integer getTotalQuestions() {
		return totalQuestions;
	}
	public void setTotalQuestions(Integer totalQuestions) {
		this.totalQuestions = totalQuestions;
	}
	public LocalDateTime getStartTime() {
		return startTime;
	}
	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}
	public LocalDateTime getEndTime() {
		return endTime;
	}
	public void setEndTime(LocalDateTime endTime) {
		this.endTime = endTime;
	}	
	public Integer getQuizDuration() {
		return quizDuration;
	}
	public void setQuizDuration(Integer quizDuration) {
		this.quizDuration = quizDuration;
	}
	
	public QuizResultDetailDTO(Long attemptId, Long studentId, String studentName, Integer score,
			Integer totalQuestions, LocalDateTime startTime, LocalDateTime endTime, Integer quizDuration) {
		super();
		this.attemptId = attemptId;
		this.studentId = studentId;
		this.studentName = studentName;
		this.score = score;
		this.totalQuestions = totalQuestions;
		this.startTime = startTime;
		this.endTime = endTime;
		this.quizDuration = quizDuration;
	}
	
	public QuizResultDetailDTO() {
	}
    
    

}
