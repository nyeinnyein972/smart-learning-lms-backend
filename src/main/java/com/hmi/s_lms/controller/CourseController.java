package com.hmi.s_lms.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hmi.s_lms.entity.Course;
import com.hmi.s_lms.entity.CourseContentDTO;
import com.hmi.s_lms.entity.Lesson;
import com.hmi.s_lms.entity.Section;
import com.hmi.s_lms.service.CourseService;
import com.hmi.s_lms.service.LessonService;
import com.hmi.s_lms.service.MaterialService;
import com.hmi.s_lms.service.SectionService;


@RestController
@RequestMapping("/api/courses")
public class CourseController {
	
	private final CourseService courseService;
	private final SectionService sectionService;
	private final LessonService lessonService;
	private final MaterialService materialService;

    public CourseController(CourseService courseService, SectionService sectionService, LessonService lessonService,
			MaterialService materialService) {
		super();
		this.courseService = courseService;
		this.sectionService = sectionService;
		this.lessonService = lessonService;
		this.materialService = materialService;
	}

	@PostMapping("/create")
    public ResponseEntity<Course> create(@RequestBody Course course) {
        return ResponseEntity.ok(courseService.createCourse(course));
    }
	
	@PostMapping("/school/{orgSlug}/create")
    public ResponseEntity<?> createCourse(
            @PathVariable("orgSlug") String orgSlug,
            @RequestBody Course course) {
        try {
            Course created = courseService.createCourse(course, orgSlug);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<Course>> getAll() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }
    
    @GetMapping("/school/{orgSlug}/all")
    public ResponseEntity<?> getAllCourses(@PathVariable("orgSlug") String orgSlug) {
        try {
            List<Course> courses = courseService.getAllCourses(orgSlug);
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getById(@PathVariable Long id) {
        return courseService.getCourseById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/join/{code}")
    public ResponseEntity<Course> getByJoinCode(@PathVariable String code) {
        Course course = courseService.getCourseByJoinCode(code);
        return ResponseEntity.ok(course);
    }
    
    @GetMapping("/organization/{orgId}")
    public ResponseEntity<List<Course>> getCoursesByOrgId(@PathVariable Long orgId) {
        return ResponseEntity.ok(courseService.findByOrganizationId(orgId));
    }
    
    @GetMapping("/organization/slug/{slug}")
    public ResponseEntity<List<Course>> getCoursesByOrgSlug(
    		@PathVariable String slug,
    		@AuthenticationPrincipal String loggedInEmail) {
            return ResponseEntity.ok(courseService.getCoursesByOrganizationSlug(slug));
    }
    
    @GetMapping("/{courseId}/contents")
    public ResponseEntity<List<CourseContentDTO>> getCourseContents(@PathVariable Long courseId) {
        List<Section> sections = sectionService.getByCourse(courseId);
        List<CourseContentDTO> contentList = new java.util.ArrayList<>();

        for (Section section : sections) {
            CourseContentDTO dto = new CourseContentDTO();
            dto.setSection(section);

            List<Lesson> lessons = lessonService.getBySection(section.getId());
            List<CourseContentDTO.LessonWithMaterials> lessonWithMaterialsList = new java.util.ArrayList<>();

            for (Lesson lesson : lessons) {
                CourseContentDTO.LessonWithMaterials lm = new CourseContentDTO.LessonWithMaterials();
                lm.setLesson(lesson);
                lm.setMaterials(materialService.getByLesson(lesson.getId()));
                lessonWithMaterialsList.add(lm);
            }
            
            dto.setLessons(lessonWithMaterialsList);
            contentList.add(dto);
        }

        return ResponseEntity.ok(contentList);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Course> update(@RequestBody Course course,
                                         @PathVariable Long id) {
        return ResponseEntity.ok(courseService.updateCourse(course, id));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok("Deleted");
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

    
    @GetMapping("/teacher/{orgSlug}/courses")
    public ResponseEntity<?> getCoursesByTeacherEmail(
            @PathVariable("orgSlug") String orgSlug,
            @RequestParam("email") String teacherEmail) {
        try {
            List<Course> courses = courseService.getCoursesByTeacherEmailAndOrgSlug(teacherEmail, orgSlug);
            return ResponseEntity.ok(courses);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ErrorResponse("Error fetching courses: " + e.getMessage()));
        }
    }

	
}
