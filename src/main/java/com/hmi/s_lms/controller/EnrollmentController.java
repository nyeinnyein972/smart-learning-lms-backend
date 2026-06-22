package com.hmi.s_lms.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hmi.s_lms.entity.Enrollment;
import com.hmi.s_lms.entity.EnrollmentStatus;
import com.hmi.s_lms.entity.Role;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.EnrollmentRepository;
import com.hmi.s_lms.repository.UserRepository;
import com.hmi.s_lms.service.EnrollmentService;

import jakarta.annotation.Nullable;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
	
	private final EnrollmentService enrollmentService;
	private final EnrollmentRepository enrollmentRepository;
	private final UserRepository userRepository;

	public EnrollmentController(EnrollmentService enrollmentService, 
			EnrollmentRepository enrollmentRepository,
			UserRepository userRepository) {
		this.enrollmentService = enrollmentService;
		this.enrollmentRepository = enrollmentRepository;
		this.userRepository = userRepository;
	}

    @PostMapping("/enroll")
    public ResponseEntity<Enrollment> enroll(@RequestBody Enrollment enrollment) {
        return ResponseEntity.ok(enrollmentService.enrollStudent(enrollment));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Enrollment>> getAll() {
        return ResponseEntity.ok(enrollmentService.getAllEnrollments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Enrollment> getById(@PathVariable Long id) {
        return enrollmentService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Enrollment>> getByCourse(
    		@PathVariable Long courseId,
    		@AuthenticationPrincipal String loggedInEmail) {
        return ResponseEntity.ok(enrollmentService.getByCourse(courseId));
    }
    
    @GetMapping("/batch/{batchId}")
    public ResponseEntity<?> getByBatch(@PathVariable("batchId") Long batchId) {
        try {
            System.out.println("📥 Getting enrollments for batch: " + batchId);
            List<Enrollment> enrollments = enrollmentService.getByBatch(batchId);
            
            List<Map<String, Object>> response = new ArrayList<>();
            for (Enrollment enrollment : enrollments) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", enrollment.getId());
                map.put("studentName", enrollment.getStudent() != null ? enrollment.getStudent().getName() : "Unknown");
                map.put("studentEmail", enrollment.getStudent() != null ? enrollment.getStudent().getEmail() : "Unknown");
                map.put("studentId", enrollment.getStudent() != null ? enrollment.getStudent().getId() : null);
                map.put("courseTitle", enrollment.getCourse() != null ? enrollment.getCourse().getTitle() : "Unknown");
                map.put("courseId", enrollment.getCourse() != null ? enrollment.getCourse().getId() : null);
                map.put("status", enrollment.getStatus() != null ? enrollment.getStatus().toString() : "PENDING");
                map.put("enrolledAt", enrollment.getEnrolledAt());
                map.put("createdAt", enrollment.getEnrolledAt());
                response.add(map);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<@Nullable Object> getByStudent(@PathVariable("studentId") Long studentId) {
        return ResponseEntity.ok(enrollmentService.getByStudent(studentId));
    }

    @PutMapping("/approve/{id}")
    public ResponseEntity<Enrollment> approve(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.approveEnrollment(id));
    }
    
    @PutMapping("/reject/{id}")
    public ResponseEntity<?> reject(@PathVariable("id") Long id) {
        try {
            Enrollment enrollment = enrollmentService.rejectEnrollment(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Enrollment rejected successfully",
                "enrollment", enrollment
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.ok("Deleted");
    }
    
    @GetMapping("/{orgSlug}/admin/batches/students/{batchId}")
    public ResponseEntity<?> getStudentsByBatchId(
            @PathVariable("orgSlug") String orgSlug,
            @PathVariable("batchId") Long batchId) {
        try {
            System.out.println("🔍 Fetching students for batch: " + batchId + " in org: " + orgSlug);
            
            List<Enrollment> enrollments = enrollmentRepository.findByBatchIdAndStatus(
                batchId, 
                EnrollmentStatus.Approved  
            );
            
            if (enrollments == null || enrollments.isEmpty()) {
                System.out.println("⚠️ No approved enrollments found for batch: " + batchId);
                return ResponseEntity.ok(new ArrayList<>());
            }
            
            System.out.println("📊 Found " + enrollments.size() + " approved enrollments");
            
            List<Long> studentIds = enrollments.stream()
                .map(Enrollment::getStudent)
                .filter(student -> student != null)
                .map(User::getId)
                .distinct()
                .collect(Collectors.toList());
            
            System.out.println("👤 Found " + studentIds.size() + " student IDs: " + studentIds);
            
            if (studentIds.isEmpty()) {
                return ResponseEntity.ok(new ArrayList<>());
            }
            
            List<User> students = userRepository.findAllById(studentIds);
            
            List<User> filteredStudents = students.stream()
                .filter(user -> user.getRole() == Role.Student)
                .collect(Collectors.toList());
                        
            filteredStudents.forEach(student -> student.setPassword(null));
            
            return ResponseEntity.ok(filteredStudents);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }


}
