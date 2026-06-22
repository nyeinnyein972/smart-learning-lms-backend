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

import com.hmi.s_lms.entity.Question;
import com.hmi.s_lms.service.QuestionService;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
	
	private final QuestionService questionService;

    public QuestionController(QuestionService service) {
        this.questionService = service;
    }

    @PostMapping("/create")
    public ResponseEntity<Question> create(@RequestBody Question question) {
        return ResponseEntity.ok(questionService.create(question));
    }

    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<Question>> getByQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(questionService.getByQuiz(quizId));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Question> update(@RequestBody Question question,
                                           @PathVariable Long id) {
        return ResponseEntity.ok(questionService.update(question, id));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
    	questionService.delete(id);
        return ResponseEntity.ok("Deleted");
    }

}
