package com.hmi.s_lms.service;


import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Organization;

public interface OrganizationService {

	Organization setupOrganization(Organization org, String adminEmail);

    List<Organization> getAllOrganizations();

    Optional<Organization> getOrganizationById(Long id);
    
    Optional<Organization> getOrganizationBySlug(String slug);

    Organization updateOrganization(Organization org, Long id);

    void deleteOrganization(Long id);
}