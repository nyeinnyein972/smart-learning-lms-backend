package com.hmi.s_lms.entity;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "quizzes")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Quiz {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private Integer duration;
    private Integer totalMarks;

    @OneToOne
    @JoinColumn(name = "post_id")
    @JsonIgnoreProperties("quiz")
    private Post post;
    
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Question> questions = new ArrayList<>();
    
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<QuizAttempt> attempts = new java.util.ArrayList<>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public Integer getTotalMarks() {
		return totalMarks;
	}

	public void setTotalMarks(Integer totalMarks) {
		this.totalMarks = totalMarks;
	}

	public List<Question> getQuestions() {
		return questions;
	}

	public void setQuestions(List<Question> questions) {
		this.questions = questions;
	}

	public Post getPost() {
		return post;
	}

	public void setPost(Post post) {
		this.post = post;
	}

	public User getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(User createdBy) {
		this.createdBy = createdBy;
	}

	public List<QuizAttempt> getAttempts() {
		return attempts;
	}

	public void setAttempts(List<QuizAttempt> attempts) {
		this.attempts = attempts;
	}

	public Quiz() {
	}	

	public Quiz(Long id, String title, Integer duration, Integer totalMarks, Post post, User createdBy,
			List<Question> questions, List<QuizAttempt> attempts) {
		super();
		this.id = id;
		this.title = title;
		this.duration = duration;
		this.totalMarks = totalMarks;
		this.post = post;
		this.createdBy = createdBy;
		this.questions = questions;
		this.attempts = attempts;
	}

	public Quiz(String title, Integer duration, Integer totalMarks, Post post, User createdBy,
			List<Question> questions, List<QuizAttempt> attempts) {
		super();
		this.title = title;
		this.duration = duration;
		this.totalMarks = totalMarks;
		this.post = post;
		this.createdBy = createdBy;
		this.questions = questions;
		this.attempts = attempts;
	}

	public Course getCourse() {
	    if (this.post != null) {
	        return this.post.getCourse();
	    }
	    return null;
	}
    

}
