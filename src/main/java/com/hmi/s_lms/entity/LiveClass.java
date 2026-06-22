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
@Table(name = "live_classes")
public class LiveClass {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String meetingLink;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @OneToOne
    @JoinColumn(name = "post_id")
    @JsonIgnoreProperties("liveClass")
    private Post post;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getMeetingLink() {
		return meetingLink;
	}

	public void setMeetingLink(String meetingLink) {
		this.meetingLink = meetingLink;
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

	public Post getPost() {
		return post;
	}

	public void setPost(Post post) {
		this.post = post;
	}

	public LiveClass() {
	}

	public LiveClass(Long id, String meetingLink, LocalDateTime startTime, LocalDateTime endTime, Post post) {
		super();
		this.id = id;
		this.meetingLink = meetingLink;
		this.startTime = startTime;
		this.endTime = endTime;
		this.post = post;
	}

	public LiveClass(String meetingLink, LocalDateTime startTime, LocalDateTime endTime, Post post) {
		super();
		this.meetingLink = meetingLink;
		this.startTime = startTime;
		this.endTime = endTime;
		this.post = post;
	}
    

}
