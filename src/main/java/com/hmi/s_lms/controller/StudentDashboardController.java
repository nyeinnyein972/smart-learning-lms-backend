package com.hmi.s_lms.controller;

import com.hmi.s_lms.entity.Organization;
import com.hmi.s_lms.entity.Role;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.OrganizationRepository;
import com.hmi.s_lms.repository.UserRepository;
import com.hmi.s_lms.service.StudentDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/{orgSlug}/student")
public class StudentDashboardController {

    private final StudentDashboardService studentDashboardService;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    public StudentDashboardController(StudentDashboardService studentDashboardService,
                                      UserRepository userRepository,
                                      OrganizationRepository organizationRepository) {
        this.studentDashboardService = studentDashboardService;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
    }

    @GetMapping("/dashboard-data")
    public ResponseEntity<?> getStudentDashboardData(
            @PathVariable("orgSlug") String orgSlug,
            @RequestHeader("Authorization") String authHeader) { 
        
        try {
            if (authHeader == null || authHeader.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of("message", "Authorization header is missing"));
            }
            
            if (!authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid Authorization header format"));
            }

            String token = authHeader.substring(7);
            String email = extractEmailFromToken(token);
            
            if (email == null || email.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid token - email not found"));
            }

            User student = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
            
            if (student.getRole() != Role.Student) {
                return ResponseEntity.status(403).body(Map.of(
                    "message", "Access denied. Only students can access this page."
                ));
            }

            Organization org = organizationRepository.findBySlug(orgSlug)
                    .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
            
            if (!student.getOrgId().equals(org.getId())) {
                return ResponseEntity.status(403).body(Map.of(
                    "message", "You don't have access to this organization"
                ));
            }

            Map<String, Object> data = studentDashboardService.getStudentDashboardData(orgSlug, student.getEmail());
            return ResponseEntity.ok(data);

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/join-class")
    public ResponseEntity<?> joinClass(
            @PathVariable("orgSlug") String orgSlug,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, String> requestBody) {
        
        try {
            if (authHeader == null || authHeader.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of("message", "Authorization header is missing"));
            }
            
            if (!authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid Authorization header format"));
            }

            String token = authHeader.substring(7);
            String email = extractEmailFromToken(token);
            
            if (email == null || email.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid token - email not found"));
            }

            User student = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
            
            if (student.getRole() != Role.Student) {
                return ResponseEntity.status(403).body(Map.of(
                    "message", "Only students can join classes"
                ));
            }

            String joinCode = requestBody.get("code");
            String joinType = requestBody.get("type"); 
            
            if (joinCode == null || joinCode.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Join code is required"));
            }
            
            Map<String, Object> response = studentDashboardService.joinClassViaCode(
                orgSlug, 
                student.getEmail(), 
                joinCode,
                joinType
            );
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
    
    @GetMapping("/enrollments")
    public ResponseEntity<?> getStudentEnrollments(
            @PathVariable("orgSlug") String orgSlug,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        
        try {
            if (authHeader == null || authHeader.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of("message", "Authorization header is missing"));
            }
            
            if (!authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid Authorization header format"));
            }

            String token = authHeader.substring(7);
            String email = extractEmailFromToken(token);
            
            if (email == null || email.isEmpty()) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid token - email not found"));
            }

            User student = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
            
            if (student.getRole() != Role.Student) {
                return ResponseEntity.status(403).body(Map.of(
                    "message", "Only students can view enrollments"
                ));
            }

            Long orgId = getOrgIdFromSlug(orgSlug);
            
            if (orgId == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Organization not found"));
            }
            
            Map<String, Object> enrollments = studentDashboardService.getStudentEnrollmentsWithBatch(student.getEmail(), orgId);
            return ResponseEntity.ok(enrollments);

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
    
    @GetMapping("/batch/{batchId}/stats")
    public ResponseEntity<?> getBatchStats(
            @PathVariable("orgSlug") String orgSlug,
            @PathVariable("batchId") Long batchId) {
        try {
            
            Map<String, Object> stats = studentDashboardService.getBatchEnrollmentStats(batchId);
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
        
    private String extractEmailFromToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length == 3) {
                String payload = new String(java.util.Base64.getDecoder().decode(parts[1]));
                
                String email = extractEmailFromPayload(payload);
                return email;
            }
        } catch (Exception e) {
            System.err.println("❌ Failed to decode token: " + e.getMessage());
        }
        return null;
    }

    private String extractEmailFromPayload(String payload) {
        int subIndex = payload.indexOf("\"sub\"");
        if (subIndex == -1) {
            subIndex = payload.indexOf("\"email\"");
        }
        
        if (subIndex != -1) {
            int colonIndex = payload.indexOf(":", subIndex);
            int quoteStart = payload.indexOf("\"", colonIndex + 1);
            int quoteEnd = payload.indexOf("\"", quoteStart + 1);
            if (quoteStart != -1 && quoteEnd != -1) {
                return payload.substring(quoteStart + 1, quoteEnd);
            }
        }
        return null;
    }

    private Long getOrgIdFromSlug(String orgSlug) {
        try {
            Organization org = organizationRepository.findBySlug(orgSlug)
                    .orElse(null);
            if (org != null) {
                return org.getId();
            }
        } catch (Exception e) {
            System.err.println("❌ Error getting org ID from slug: " + e.getMessage());
        }
        return null;
    }
}