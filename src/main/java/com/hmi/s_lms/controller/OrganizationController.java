package com.hmi.s_lms.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hmi.s_lms.entity.Organization;
import com.hmi.s_lms.service.EmailService;
import com.hmi.s_lms.service.OrganizationService;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {
	
	private final OrganizationService organizationService;
	private final EmailService emailService;
	
	public OrganizationController(OrganizationService organizationService, EmailService emailService) {
        this.organizationService = organizationService;
        this.emailService = emailService;
    }
	
	@PostMapping("/setup")
    public ResponseEntity<Organization> setupOrganization(
            @RequestBody Organization org,
            @RequestParam String adminEmail) {
		Organization savedOrg = organizationService.setupOrganization(org, adminEmail);
        
        try {
            emailService.sendRegistrationLink(adminEmail, savedOrg.getName(), savedOrg.getSlug(), savedOrg.getId());
        } catch (Exception e) {
            System.err.println("❌ Email sending failed: " + e.getMessage());
        }
        
        return ResponseEntity.ok(savedOrg);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Organization>> getAll() {
        return ResponseEntity.ok(organizationService.getAllOrganizations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Organization> getById(@PathVariable Long id) {
        return organizationService.getOrganizationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/slug/{slug}")
    public ResponseEntity<Organization> getBySlug(@PathVariable String slug) {
        return organizationService.getOrganizationBySlug(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Organization> update(@RequestBody Organization org,
                                               @PathVariable Long id) {
        return ResponseEntity.ok(organizationService.updateOrganization(org, id));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        organizationService.deleteOrganization(id);
        return ResponseEntity.ok("Deleted");
    }

}
