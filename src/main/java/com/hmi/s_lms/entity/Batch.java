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
@Table(name = "batches")
public class Batch {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String year;
    
    @Column(unique = true)
    private String joinCode;

    private LocalDateTime createdAt;
    
	@ManyToOne
    @JoinColumn(name = "org_id")
    private Organization organization;

    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getYear() {
		return year;
	}

	public void setYear(String year) {
		this.year = year;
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

	public Batch(String name, String year, String joinCode, Organization organization) {
		super();
		this.name = name;
		this.year = year;
		this.joinCode = joinCode;
		this.createdAt = LocalDateTime.now();
		this.organization = organization;
	}

	public Batch(Long id, String name, String year, String joinCode, LocalDateTime createdAt, Organization organization) {
		super();
		this.id = id;
		this.name = name;
		this.year = year;
		this.joinCode = joinCode;
		this.createdAt = createdAt;
		this.organization = organization;
	}
    
    public Batch() {
	}

}
