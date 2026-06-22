package com.hmi.s_lms.controller;

import java.io.File;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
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
import org.springframework.web.multipart.MultipartFile;

import com.hmi.s_lms.entity.Lesson;
import com.hmi.s_lms.entity.Section;
import com.hmi.s_lms.service.LessonService;


@RestController
@RequestMapping("/api/lessons")
public class LessonController {
	
	private final LessonService lessonService;
	
    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createLesson(
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("sectionId") Long sectionId,
            @RequestParam(value = "attachedFile", required = false) MultipartFile attachedFile) throws IOException {
    	
        Lesson lesson = new Lesson();
        lesson.setTitle(title);
        lesson.setContent(content);
        
        Section section = new Section();
        section.setId(sectionId);
        lesson.setSection(section);

        if (attachedFile != null && !attachedFile.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + attachedFile.getOriginalFilename();
            
            String projectPath = System.getProperty("user.dir");
            String uploadDir = projectPath + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "static" + File.separator + "uploads";
            
            File folder = new File(uploadDir);
            if (!folder.exists()) {
                folder.mkdirs();
            }
            
            Path targetPath = Paths.get(uploadDir).resolve(fileName);
            Files.copy(attachedFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            lesson.setVideoUrl("/uploads/" + fileName);
        }

        return ResponseEntity.ok(lessonService.createLesson(lesson));
    
    }

    @GetMapping("/all")
    public ResponseEntity<List<Lesson>> getAll() {
        return ResponseEntity.ok(lessonService.getAllLessons());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lesson> getById(@PathVariable Long id) {
        return lessonService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/section/{sectionId}")
    public ResponseEntity<List<Lesson>> getBySection(@PathVariable Long sectionId) {
        return ResponseEntity.ok(lessonService.getBySection(sectionId));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Lesson> update(@RequestBody Lesson lesson,
                                         @PathVariable Long id) {
        return ResponseEntity.ok(lessonService.updateLesson(lesson, id));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.ok("Deleted");
    }


}
