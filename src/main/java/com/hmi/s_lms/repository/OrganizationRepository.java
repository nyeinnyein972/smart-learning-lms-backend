package com.hmi.s_lms.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hmi.s_lms.entity.Organization;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {

	Optional<Organization> findByName(String name);
	
	Optional<Organization> findBySlug(String slug);
	
}
