package com.hmi.s_lms.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hmi.s_lms.entity.Material;
import com.hmi.s_lms.service.MaterialService;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {
	
	private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @PostMapping("/upload/{lessonId}")
    public ResponseEntity<Material> upload(@PathVariable Long lessonId,
                                           @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(materialService.uploadMaterial(lessonId, file));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Material>> getAll() {
        return ResponseEntity.ok(materialService.getAllMaterials());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Material> getById(@PathVariable Long id) {
        return materialService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<List<Material>> getByLesson(@PathVariable Long lessonId) {
        return ResponseEntity.ok(materialService.getByLesson(lessonId));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return ResponseEntity.ok("Deleted");
    }

}
