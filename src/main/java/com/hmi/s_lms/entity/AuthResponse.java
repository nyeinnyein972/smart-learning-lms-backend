package com.hmi.s_lms.entity;

public class AuthResponse {
	
	private String token;

    private Long id;

    private String name;

    private String email;

    private String role;

    private String profileImg;
    
    private Long org_id;
    
    private String orgType;

	public String getOrgType() {
		return orgType;
	}

	public void setOrgType(String orgType) {
		this.orgType = orgType;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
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
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public Long getOrg_id() {
		return org_id;
	}

	public void setOrg_id(Long org_id) {
		this.org_id = org_id;
	}

	public String getProfileImg() {
		return profileImg;
	}

	public void setProfileImg(String profileImg) {
		this.profileImg = profileImg;
	}

	public AuthResponse() {
	}
	
	public AuthResponse(String token,
            Long id,
            String name,
            String email,
            String role,
            String profileImg,
            Long org_id,
            String orgType) {

	this.token = token;
	this.id = id;
	this.name = name;
	this.email = email;
	this.role = role;
	this.profileImg = profileImg;
	this.org_id = org_id;
	this.orgType = orgType;
	}
	

}
