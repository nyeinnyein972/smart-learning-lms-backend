package com.hmi.s_lms.service;

import java.util.List;


import java.util.Optional;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Organization;
import com.hmi.s_lms.repository.OrganizationRepository;

@Service
public class OrganizationServiceImpl implements OrganizationService {
	
	private final OrganizationRepository organizationRepository;
	
	public OrganizationServiceImpl(OrganizationRepository organizationRepository, JavaMailSender mailSender) {
        this.organizationRepository = organizationRepository;
    }

	@Override
	public Organization setupOrganization(Organization org, String adminEmail) {
	    if (organizationRepository.findByName(org.getName()).isPresent()) {
	        throw new RuntimeException("Organization name '" + org.getName() + "' already exists!");
	    }

	    org.setActive(true);
	    Organization savedOrg = organizationRepository.save(org);

	    return savedOrg;
	}

	@Override
	public List<Organization> getAllOrganizations() {
		// TODO Auto-generated method stub
		return organizationRepository.findAll();
	}

	@Override
	public Optional<Organization> getOrganizationById(Long id) {
		// TODO Auto-generated method stub
		return organizationRepository.findById(id);
	}

	@Override
	public Organization updateOrganization(Organization org, Long id) {
		// TODO Auto-generated method stub
		Organization old = organizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        old.setName(org.getName());
        old.setType(org.getType());
        old.setActive(org.getActive());

        return organizationRepository.save(old);
	}

	@Override
	public void deleteOrganization(Long id) {
		// TODO Auto-generated method stub
		organizationRepository.deleteById(id);
	}

	@Override
	public Optional<Organization> getOrganizationBySlug(String slug) {
		// TODO Auto-generated method stub
		return organizationRepository.findBySlug(slug);
	}
	

}
