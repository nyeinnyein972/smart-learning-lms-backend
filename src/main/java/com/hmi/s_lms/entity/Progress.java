package com.hmi.s_lms.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "progress", uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "lesson_id"}))
public class Progress {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Boolean completed = false;

    private LocalDateTime completedAt;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private User student;

    @ManyToOne
    @JoinColumn(name = "lesson_id")
    private Lesson lesson;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Boolean getCompleted() {
		return completed;
	}

	public void setCompleted(Boolean completed) {
		this.completed = completed;
	}

	public LocalDateTime getCompletedAt() {
		return completedAt;
	}

	public void setCompletedAt(LocalDateTime completedAt) {
		this.completedAt = completedAt;
	}

	public User getStudent() {
		return student;
	}

	public void setStudent(User student) {
		this.student = student;
	}

	public Lesson getLesson() {
		return lesson;
	}

	public void setLesson(Lesson lesson) {
		this.lesson = lesson;
	}

	public Progress(Long id, Boolean completed, LocalDateTime completedAt, User student, Lesson lesson) {
		super();
		this.id = id;
		this.completed = completed;
		this.completedAt = completedAt;
		this.student = student;
		this.lesson = lesson;
	}

	public Progress(Boolean completed, LocalDateTime completedAt, User student, Lesson lesson) {
		super();
		this.completed = completed;
		this.completedAt = completedAt;
		this.student = student;
		this.lesson = lesson;
	}

	public Progress() {
	}

}
