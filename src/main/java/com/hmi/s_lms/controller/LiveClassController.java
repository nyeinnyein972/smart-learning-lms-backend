package com.hmi.s_lms.controller;

import java.util.List;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hmi.s_lms.entity.LiveClass;
import com.hmi.s_lms.service.LiveClassService;

@RestController
@RequestMapping("/api/live-classes")
public class LiveClassController {
	
	private final LiveClassService liveClassService;

    public LiveClassController(LiveClassService liveClassService) {
        this.liveClassService = liveClassService;
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> requestData) {
        try {
            String accessToken = (String) requestData.get("accessToken");
            
            LiveClass liveClass = new LiveClass();
            liveClass.setStartTime(java.time.LocalDateTime.parse((String) requestData.get("startTime")));
            liveClass.setEndTime(java.time.LocalDateTime.parse((String) requestData.get("endTime")));
                        
            LiveClass savedLiveClass = liveClassService.createWithGoogleMeet(liveClass, accessToken);
            return ResponseEntity.ok(savedLiveClass);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<LiveClass>> getAll() {
        return ResponseEntity.ok(liveClassService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LiveClass> getById(@PathVariable Long id) {
        return liveClassService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@RequestBody Map<String, Object> requestData, @PathVariable Long id) {
        try {
            String accessToken = (String) requestData.get("accessToken");
            
            LiveClass liveClass = new LiveClass();
            liveClass.setStartTime(java.time.LocalDateTime.parse((String) requestData.get("startTime")));
            liveClass.setEndTime(java.time.LocalDateTime.parse((String) requestData.get("endTime")));
            
            LiveClass updatedLiveClass = liveClassService.update(liveClass, id, accessToken);
            return ResponseEntity.ok(updatedLiveClass);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        liveClassService.delete(id);
        return ResponseEntity.ok("Deleted");
    }

}
