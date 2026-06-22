package com.hmi.s_lms.controller;

import com.hmi.s_lms.service.InstructorDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/{orgSlug}/instructor")
public class InstructorDashboardController {

    private final InstructorDashboardService instructorDashboardService;

    public InstructorDashboardController(InstructorDashboardService instructorDashboardService) {
        this.instructorDashboardService = instructorDashboardService;
    }

    @GetMapping("/dashboard-data")
    public ResponseEntity<?> getInstructorDashboardData(
            @PathVariable String orgSlug,
            @AuthenticationPrincipal String teacherEmail) {
        try {
            Map<String, Object> data = instructorDashboardService.getInstructorDashboardData(orgSlug, teacherEmail);
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}