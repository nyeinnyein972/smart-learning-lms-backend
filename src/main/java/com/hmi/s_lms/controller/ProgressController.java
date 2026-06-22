package com.hmi.s_lms.controller;

import java.util.List;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hmi.s_lms.entity.Progress;
import com.hmi.s_lms.service.ProgressService;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {
	
	private final ProgressService progressService;

	public ProgressController(ProgressService progressService) {
		super();
		this.progressService = progressService;
	}
	
	@PostMapping("/complete")
    public ResponseEntity<Progress> complete(
            @RequestParam Long studentId,
            @RequestParam Long lessonId) {

        return ResponseEntity.ok(progressService.markComplete(studentId, lessonId));
    }
	
	@GetMapping("/student/{studentId}")
    public ResponseEntity<List<Progress>> getProgress(@PathVariable Long studentId) {
        return ResponseEntity.ok(progressService.getStudentProgress(studentId));
    }

}
