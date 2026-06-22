package com.hmi.s_lms.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hmi.s_lms.entity.Batch;
import com.hmi.s_lms.service.BatchService;

@RestController
@RequestMapping("/api/{orgSlug}/admin/batches")
public class BatchController {
    
    private final BatchService batchService;

    public BatchController(BatchService batchService) {
        this.batchService = batchService;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createBatch(
            @PathVariable("orgSlug") String orgSlug,
            @RequestBody Batch batch) {
        try {
            Batch created = batchService.createBatch(batch, orgSlug);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllBatches(@PathVariable("orgSlug") String orgSlug) {
        try {
            List<Batch> batches = batchService.getAllBatches(orgSlug);
            return ResponseEntity.ok(batches);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Batch> getById(@PathVariable("orgSlug") String orgSlug, 
                                         @PathVariable("id") Long id) {
        return batchService.getBatchById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/join/{code}")
    public ResponseEntity<Optional<Batch>> getByJoinCode(@PathVariable String code) {
        Optional<Batch> batch = batchService.getBatchByJoinCode(code);
        if (batch != null) {
            return ResponseEntity.ok(batch);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateBatch(
            @PathVariable("orgSlug") String orgSlug,
            @PathVariable("id") Long id,             
            @RequestBody Batch batch) {
        try {
            Batch updated = batchService.updateBatch(batch, id);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteBatch(
            @PathVariable("orgSlug") String orgSlug, 
            @PathVariable("id") Long id) {        
        try {
            batchService.deleteBatch(id);
            return ResponseEntity.ok(new SuccessResponse("Batch deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ErrorResponse(e.getMessage()));
        }
    }
    
    static class ErrorResponse {
        private String message;
        private int status = 500;
        private String timestamp = java.time.LocalDateTime.now().toString();
        
        public ErrorResponse(String message) { this.message = message; }
        public String getMessage() { return message; }
        public int getStatus() { return status; }
        public String getTimestamp() { return timestamp; }
    }
    
    static class SuccessResponse {
        private String message;
        public SuccessResponse(String message) { this.message = message; }
        public String getMessage() { return message; }
    }
}