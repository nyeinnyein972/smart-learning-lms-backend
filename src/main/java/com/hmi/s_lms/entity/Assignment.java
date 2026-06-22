package com.hmi.s_lms.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "assignments")
public class Assignment {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private Integer totalMarks;

    private LocalDateTime deadline;
    
    private Boolean allowFileUpload = false;

	@OneToOne
    @JoinColumn(name = "post_id")
	@JsonIgnoreProperties("assignment")
    private Post post;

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

	public Integer getTotalMarks() {
		return totalMarks;
	}

	public void setTotalMarks(Integer totalMarks) {
		this.totalMarks = totalMarks;
	}

	public LocalDateTime getDeadline() {
		return deadline;
	}

	public void setDeadline(LocalDateTime deadline) {
		this.deadline = deadline;
	}	

    public Boolean getAllowFileUpload() {
		return allowFileUpload;
	}

	public void setAllowFileUpload(Boolean allowFileUpload) {
		this.allowFileUpload = allowFileUpload;
	}


	public Post getPost() {
		return post;
	}

	public void setPost(Post post) {
		this.post = post;
	}

	public Assignment() {
	}

	public Assignment(Long id, String title, Integer totalMarks, LocalDateTime deadline, Boolean allowFileUpload,
			Post post) {
		super();
		this.id = id;
		this.title = title;
		this.totalMarks = totalMarks;
		this.deadline = deadline;
		this.allowFileUpload = allowFileUpload;
		this.post = post;
	}

	public Assignment(String title, Integer totalMarks, LocalDateTime deadline, Boolean allowFileUpload, Post post) {
		super();
		this.title = title;
		this.totalMarks = totalMarks;
		this.deadline = deadline;
		this.allowFileUpload = allowFileUpload;
		this.post = post;
	}

	
    

}
