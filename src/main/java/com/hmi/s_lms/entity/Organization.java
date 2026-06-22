package com.hmi.s_lms.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "organizations")
public class Organization {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String name;
	
	@Column(name = "slug", unique = true, nullable = false)
    private String slug;
	
	@Enumerated(EnumType.STRING)
	private OrgType type;
	
	private Boolean active = true;
	
	@Column(name = "create_at", updatable = false)
	private LocalDateTime createAt;
	
	@PrePersist
    protected void onCreate() {
		if (this.createAt == null) {
			this.createAt = LocalDateTime.now();
		}
		generateSlug();
    }
	
	private void generateSlug() {
        if (this.name != null && !this.name.isEmpty()) {
            this.slug = this.name.toLowerCase()
                                .trim()
                                .replaceAll("[^a-z0-9\\s-]", "")
                                .replaceAll("\\s+", "-")
                                .replaceAll("-+", "-");
        }
    }
	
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
		generateSlug();
	}
	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public OrgType getType() {
		return type;
	}
	public void setType(OrgType type) {
		this.type = type;
	}
	public Boolean getActive() {
		return active;
	}
	public void setActive(Boolean active) {
		this.active = active;
	}
	public LocalDateTime getCreateAt() {
		return createAt;
	}
	public void setCreateAt(LocalDateTime createAt) {
		this.createAt = createAt;
	}
	
	public Organization(String name, OrgType type) {
		super();
		this.name = name;
		this.type = type;
		this.active = true;
		this.createAt = LocalDateTime.now();
		generateSlug();
	}
	public Organization(Long id, String name, OrgType type, Boolean active, LocalDateTime createAt) {
		super();
		this.id = id;
		this.name = name;
		this.type = type;
		this.active = active;
		this.createAt = createAt;
		generateSlug();
	}
	
	public Organization() {
		this.active = true;
	}

}
