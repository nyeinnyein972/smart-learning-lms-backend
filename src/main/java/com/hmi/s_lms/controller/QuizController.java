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

import com.hmi.s_lms.entity.Quiz;
import com.hmi.s_lms.service.QuizService;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {
	
	private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping("/create")
    public ResponseEntity<Quiz> create(@RequestBody Quiz quiz) {
        return ResponseEntity.ok(quizService.create(quiz));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Quiz>> getAll() {
        return ResponseEntity.ok(quizService.getAll());
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Quiz>> getByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(quizService.getByUserId(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Quiz> getById(@PathVariable Long id) {
        return quizService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Quiz> update(@RequestBody Quiz quiz,
                                       @PathVariable Long id) {
        return ResponseEntity.ok(quizService.update(quiz, id));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        quizService.delete(id);
        return ResponseEntity.ok("Deleted");
    }

}
