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
@Table(name = "lessons")
public class Lesson {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String videoUrl;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "section_id")
    private Section section;
    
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

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getVideoUrl() {
		return videoUrl;
	}

	public void setVideoUrl(String videoUrl) {
		this.videoUrl = videoUrl;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public Section getSection() {
		return section;
	}

	public void setSection(Section section) {
		this.section = section;
	}

	public Lesson() {
		this.createdAt = LocalDateTime.now();
	}

	public Lesson(String title, String content, String videoUrl, Section section) {
		super();
		this.title = title;
		this.content = content;
		this.videoUrl = videoUrl;
		this.createdAt = LocalDateTime.now();
		this.section = section;
	}

	public Lesson(Long id, String title, String content, String videoUrl, LocalDateTime createdAt, Section section) {
		super();
		this.id = id;
		this.title = title;
		this.content = content;
		this.videoUrl = videoUrl;
		this.createdAt = createdAt;
		this.section = section;
	}
	
	

}
