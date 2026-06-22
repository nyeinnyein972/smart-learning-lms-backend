package com.hmi.s_lms.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "courses")
public class Course {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(unique = true)
    private String joinCode;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @ManyToOne
    @JoinColumn(name = "org_id")
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "batch_id", nullable = true)
    private Batch batch;

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private User teacher;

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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getJoinCode() {
		return joinCode;
	}

	public void setJoinCode(String joinCode) {
		this.joinCode = joinCode;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public Organization getOrganization() {
		return organization;
	}

	public void setOrganization(Organization organization) {
		this.organization = organization;
	}

	public Batch getBatch() {
		return batch;
	}

	public void setBatch(Batch batch) {
		this.batch = batch;
	}

	public User getTeacher() {
		return teacher;
	}

	public void setTeacher(User teacher) {
		this.teacher = teacher;
	}

	public Course() {
	}	

	public Course(String title, String description, String joinCode, LocalDateTime createdAt, Organization organization,
			Batch batch, User teacher) {
		super();
		this.title = title;
		this.description = description;
		this.joinCode = joinCode;
		this.createdAt = LocalDateTime.now();
		this.organization = organization;
		this.batch = batch;
		this.teacher = teacher;
	}

	public Course(Long id, String title, String description, String joinCode, LocalDateTime createdAt,
			Organization organization, Batch batch, User teacher) {
		super();
		this.id = id;
		this.title = title;
		this.description = description;
		this.joinCode = joinCode;
		this.createdAt = createdAt;
		this.organization = organization;
		this.batch = batch;
		this.teacher = teacher;
	}
	
	
    
    

}
