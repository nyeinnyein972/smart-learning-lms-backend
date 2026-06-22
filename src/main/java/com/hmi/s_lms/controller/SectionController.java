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
import org.springframework.web.bind.annotation.RestController;

import com.hmi.s_lms.entity.Section;
import com.hmi.s_lms.service.SectionService;

@RestController
@RequestMapping("/api/sections")
public class SectionController {
	
	private final SectionService sectionService;

    public SectionController(SectionService sectionService) {
        this.sectionService = sectionService;
    }
    
    @PostMapping("/create")
    public ResponseEntity<Section> create(@RequestBody Section section) {
        return ResponseEntity.ok(sectionService.createSection(section));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Section>> getAll() {
        return ResponseEntity.ok(sectionService.getAllSections());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Section> getById(@PathVariable Long id) {
        return sectionService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Section>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(sectionService.getByCourse(courseId));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Section> update(@RequestBody Section section,
                                          @PathVariable Long id) {
        return ResponseEntity.ok(sectionService.updateSection(section, id));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        sectionService.deleteSection(id);
        return ResponseEntity.ok("Deleted");
    }

}
