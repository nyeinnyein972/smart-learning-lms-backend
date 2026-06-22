package com.hmi.s_lms.controller;

import java.nio.file.Files;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.hmi.s_lms.entity.AuthResponse;
import com.hmi.s_lms.entity.Course;
import com.hmi.s_lms.entity.LoginRequest;
import com.hmi.s_lms.entity.Organization;
import com.hmi.s_lms.entity.Role;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.OrganizationRepository;
import com.hmi.s_lms.service.EmailService;
import com.hmi.s_lms.service.UserService;

import java.io.IOException;

@RestController
@RequestMapping("/api/{orgSlug}")
public class UserController {
    
    private final UserService userService;
    private final EmailService emailService;
    private final OrganizationRepository organizationRepository;

    public UserController(UserService userService, EmailService emailService,
			OrganizationRepository organizationRepository) {
		super();
		this.userService = userService;
		this.emailService = emailService;
		this.organizationRepository = organizationRepository;
	}
    
    @PostMapping("/users/register")
    public ResponseEntity<User> register(
            @PathVariable ("orgSlug")String orgSlug,
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("role") String role,
            @RequestParam(value = "batchId", required = false) Long batchId,
            @RequestParam(value = "image", required = false) MultipartFile image
        ) throws IOException {
            
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPassword(password);
            user.setRole(Role.valueOf(role));

            if (image != null && !image.isEmpty()) {
                String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
                Path path = Paths.get("src/main/resources/static/uploads/" + fileName);
                Files.createDirectories(path.getParent());
                Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
                user.setProfileImg("/uploads/" + fileName);
            }
            
            User registeredUser = userService.register(user, orgSlug, batchId);

            try {
                String cleanSlug = orgSlug.toLowerCase().trim();
                
                String displayOrgName = cleanSlug.toUpperCase(); 
                
                emailService.sendLoginLink(registeredUser.getEmail(), displayOrgName, cleanSlug);
                
            } catch (Exception e) {
                System.err.println("❌ Could not send login email: " + e.getMessage());
                e.printStackTrace();
            }
            return ResponseEntity.ok(registeredUser);
            
        }

    @PostMapping("/users/login")
    public ResponseEntity<AuthResponse> login(
            @PathVariable String orgSlug,
            @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                userService.login(
                        request.getEmail(),
                        request.getPassword(),
                        orgSlug
                )
        );
    }

    @GetMapping("/users/all")
    public ResponseEntity<List<User>> getAll(@PathVariable String orgSlug) {
        return ResponseEntity.ok(userService.getAllUsersByOrg(orgSlug));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getById(@PathVariable String orgSlug, @PathVariable Long id) {
        return userService.getUserByIdAndOrg(id, orgSlug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/users/update/{id}")
    public ResponseEntity<User> update(@PathVariable String orgSlug, 
            @RequestBody User user,
            @PathVariable Long id) {
		return ResponseEntity.ok(userService.updateUser(user, id, orgSlug));
		}

    @DeleteMapping("/users/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable String orgSlug, @PathVariable Long id) {
        userService.deleteUser(id, orgSlug);
        return ResponseEntity.ok("Deleted");
    }

    @GetMapping("/admin/stats")
    public ResponseEntity<Map<String, Object>> getAdminStats(@PathVariable String orgSlug) {
        Map<String, Object> stats = new HashMap<>();
        
        long totalStudents = userService.countStudentsByOrg(orgSlug);
        long totalTeachers = userService.countTeachersByOrg(orgSlug);
        List<Course> totalCourses = userService.countCoursesByOrg(orgSlug);
        
        stats.put("totalStudents", totalStudents);
        stats.put("totalTeachers", totalTeachers);
        stats.put("totalCourses", totalCourses);
        stats.put("activeWorkspace", orgSlug.toUpperCase());

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/admin/courses")
    public ResponseEntity<List<Map<String, Object>>> getAdminCourses(@PathVariable("orgSlug") String orgSlug) {
        List<Map<String, Object>> coursesList = new ArrayList<>();
        
        List<Course> dbCourses = userService.getCoursesByOrg(orgSlug);
        
        String[] gradients = {
            "linear-gradient(135deg, #4f46e5, #3b82f6)",
            "linear-gradient(135deg, #059669, #10b981)",
            "linear-gradient(135deg, #dc2626, #ef4444)",
            "linear-gradient(135deg, #ea580c, #f97316)"
        };
        
        int index = 0;
        for (Course course : dbCourses) {
            Map<String, Object> c = new HashMap<>();
            c.put("id", course.getId());
            c.put("name", course.getTitle());      
            c.put("code", course.getJoinCode()); 
            
            String teacherName = (course.getTeacher() != null) ? course.getTeacher().getName() : "No Teacher Assigned";
            c.put("teacherName", teacherName);
            
            c.put("studentCount", 0); 
            
            c.put("bgGradient", gradients[index % gradients.length]);
            index++;
            
            coursesList.add(c);
        }
        
        return ResponseEntity.ok(coursesList);
    }
    
    @GetMapping("/admin/teachers")
    public ResponseEntity<List<User>> getAdminTeachers(@PathVariable ("orgSlug") String orgSlug) {
        try {            
            Organization org = organizationRepository.findBySlug(orgSlug)
                    .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
            
            System.out.println("Found organization: " + org.getName() + " (ID: " + org.getId() + ")");
            
            List<User> allUsers = userService.getAllUsersByOrg(orgSlug);
            List<User> teachersOnly = new ArrayList<>();
            
            for (User user : allUsers) {
                if (user.getRole() != null && 
                    user.getRole().toString().toLowerCase().contains("teacher")) {
                    teachersOnly.add(user);
                }
            }
            
            return ResponseEntity.ok(teachersOnly);
            
        } catch (Exception e) {
            System.err.println("Error in getAdminTeachers: " + e.getMessage());
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/admin/students")
    public ResponseEntity<?> getRegisteredStudents(@PathVariable("orgSlug") String orgSlug) {
        try {            
            Organization org = organizationRepository.findBySlug(orgSlug)
                    .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
            
            System.out.println("Found organization: " + org.getName() + " (ID: " + org.getId() + ")");
            
            List<User> allUsers = userService.getAllUsersByOrg(orgSlug);
            List<User> studentsOnly = new ArrayList<>();
            
            for (User user : allUsers) {
                if (user.getRole() != null && 
                    user.getRole().toString().equalsIgnoreCase("STUDENT")) {
                    studentsOnly.add(user);
                }
            }
            
            studentsOnly.sort((a, b) -> {
                if (a.getCreatedAt() == null) return 1;
                if (b.getCreatedAt() == null) return -1;
                return b.getCreatedAt().compareTo(a.getCreatedAt());
            });
            
            return ResponseEntity.ok(studentsOnly);
            
        } catch (Exception e) {
            System.err.println("❌ Error in getRegisteredStudents: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                "message", "Error fetching registered students: " + e.getMessage()
            ));
        }
    }
    
}