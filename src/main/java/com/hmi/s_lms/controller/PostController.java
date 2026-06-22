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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hmi.s_lms.entity.Assignment;
import com.hmi.s_lms.entity.Course;
import com.hmi.s_lms.entity.LiveClass;
import com.hmi.s_lms.entity.Post;
import com.hmi.s_lms.entity.PostType;
import com.hmi.s_lms.entity.Quiz;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.service.PostService;
import com.hmi.s_lms.service.PostServiceImpl;

@RestController
@RequestMapping("/api/posts")
public class PostController {
	
	private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> requestData) {
        try {
            String accessToken = (String) requestData.get("accessToken");
            
            Post post = new Post();
            post.setContent((String) requestData.get("content"));
            
            if (requestData.get("type") != null) {
                post.setType(PostType.valueOf((String) requestData.get("type")));
            }
            
            if (requestData.get("courseId") != null) {
                Course course = new Course();
                course.setId(Long.valueOf(requestData.get("courseId").toString()));
                post.setCourse(course);
            }
            
            if (requestData.get("teacherId") != null && !requestData.get("teacherId").toString().isEmpty()) {
                User teacher = new User();
                teacher.setId(Long.valueOf(requestData.get("teacherId").toString()));
                post.setTeacher(teacher);
            }
            
            if (requestData.get("quizId") != null && !requestData.get("quizId").toString().isEmpty()) {
                Quiz quiz = new Quiz();
                quiz.setId(Long.valueOf(requestData.get("quizId").toString()));
                post.setQuiz(quiz);
            }

            if (post.getType() == PostType.Live) {
                LiveClass liveClass = new LiveClass();
                
                if (requestData.get("startTime") != null && !requestData.get("startTime").toString().isEmpty()) {
                    liveClass.setStartTime(java.time.LocalDateTime.parse((String) requestData.get("startTime")));
                }
                if (requestData.get("endTime") != null && !requestData.get("endTime").toString().isEmpty()) {
                    liveClass.setEndTime(java.time.LocalDateTime.parse((String) requestData.get("endTime")));
                }
                
                post.setLiveClass(liveClass);
            }
            
            if (post.getType() == PostType.Assignment && requestData.get("assignment") != null) {
                Map<String, Object> assignMap = (Map<String, Object>) requestData.get("assignment");
                com.hmi.s_lms.entity.Assignment assignment = new Assignment();
                assignment.setTitle((String) assignMap.get("title"));
                if (assignMap.get("deadline") != null) {
                    assignment.setDeadline(java.time.LocalDateTime.parse((String) assignMap.get("deadline")));
                }
                if (assignMap.get("totalMarks") != null) {
                    assignment.setTotalMarks(Integer.valueOf(assignMap.get("totalMarks").toString()));
                }
                if (assignMap.get("allowFileUpload") != null) {
                    assignment.setAllowFileUpload((Boolean) assignMap.get("allowFileUpload"));
                }
                post.setAssignment(assignment);
            }

            PostServiceImpl impl = (PostServiceImpl) postService;
            Post savedPost = impl.createPostWithMeet(post, accessToken);
            
            return ResponseEntity.ok(savedPost);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Post>> getByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(postService.getByCourse(courseId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Post> getById(@PathVariable Long id) {
        return postService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/organization/{orgId}")
    public ResponseEntity<List<Post>> getByOrganization(@PathVariable Long orgId) {
        return ResponseEntity.ok(postService.getByOrganization(orgId));
    }
    
    @GetMapping("/teacher/{orgSlug}/posts")
    public ResponseEntity<List<Post>> getByTeacherEmailAndOrgSlug(
            @PathVariable String orgSlug, 
            @RequestParam String email) {
        return ResponseEntity.ok(postService.getByTeacherEmailAndOrgSlug(email, orgSlug));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(@RequestBody Map<String, Object> requestData, @PathVariable Long id) {
        try {
            String accessToken = (String) requestData.get("accessToken");
            
            Post post = new Post();
            post.setContent((String) requestData.get("content"));
            
            if (requestData.get("type") != null) {
                post.setType(PostType.valueOf((String) requestData.get("type")));
            }
            
            if (requestData.get("courseId") != null) {
                Course course = new Course();
                course.setId(Long.valueOf(requestData.get("courseId").toString()));
                post.setCourse(course);
            }
            
            if (requestData.get("quizId") != null && !requestData.get("quizId").toString().isEmpty()) {
                Quiz quiz = new Quiz();
                quiz.setId(Long.valueOf(requestData.get("quizId").toString()));
                post.setQuiz(quiz);
            } else {
                post.setQuiz(null);
            }
            
            if (post.getType() == PostType.Assignment && requestData.get("assignment") != null) {
                Map<String, Object> assignMap = (Map<String, Object>) requestData.get("assignment");
                Assignment assignment = new Assignment();
                assignment.setTitle((String) assignMap.get("title"));
                
                if (assignMap.get("deadline") != null && !assignMap.get("deadline").toString().isEmpty()) {
                    assignment.setDeadline(java.time.LocalDateTime.parse((String) assignMap.get("deadline")));
                }
                if (assignMap.get("totalMarks") != null) {
                    assignment.setTotalMarks(Integer.valueOf(assignMap.get("totalMarks").toString()));
                }
                if (assignMap.get("allowFileUpload") != null) {
                    assignment.setAllowFileUpload((Boolean) assignMap.get("allowFileUpload"));
                }
                post.setAssignment(assignment);
            }
            
            if (post.getType() == PostType.Live) {
                LiveClass liveClass = new LiveClass();
                
                if (requestData.get("startTime") != null && !requestData.get("startTime").toString().isEmpty()) {
                    liveClass.setStartTime(java.time.LocalDateTime.parse((String) requestData.get("startTime")));
                }
                if (requestData.get("endTime") != null && !requestData.get("endTime").toString().isEmpty()) {
                    liveClass.setEndTime(java.time.LocalDateTime.parse((String) requestData.get("endTime")));
                }      
                post.setLiveClass(liveClass);
            }

            PostServiceImpl impl = (PostServiceImpl) postService;
            Post updatedPost = impl.updatePostWithMeet(post, id, accessToken);
            
            return ResponseEntity.ok(updatedPost);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.ok("Deleted");
    }

}
