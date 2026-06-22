package com.hmi.s_lms.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "results")
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer score;

    private Integer totalQuestions;

    @ManyToOne
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private User student;

    @ManyToOne
    @JoinColumn(name = "attempt_id")
    private QuizAttempt attempt;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public Quiz getQuiz() {
		return quiz;
	}

	public void setQuiz(Quiz quiz) {
		this.quiz = quiz;
	}

	public User getStudent() {
		return student;
	}

	public void setStudent(User student) {
		this.student = student;
	}

	public QuizAttempt getAttempt() {
		return attempt;
	}

	public void setAttempt(QuizAttempt attempt) {
		this.attempt = attempt;
	}

	public Result(Long id, Integer score, Integer totalQuestions, Quiz quiz, User student, QuizAttempt attempt) {
		super();
		this.id = id;
		this.score = score;
		this.totalQuestions = totalQuestions;
		this.quiz = quiz;
		this.student = student;
		this.attempt = attempt;
	}

	public Result(Integer score, Integer totalQuestions, Quiz quiz, User student, QuizAttempt attempt) {
		super();
		this.score = score;
		this.totalQuestions = totalQuestions;
		this.quiz = quiz;
		this.student = student;
		this.attempt = attempt;
	}

	public Result() {
	}


}
