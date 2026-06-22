package com.hmi.s_lms.controller;

import java.util.List;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hmi.s_lms.entity.Answer;
import com.hmi.s_lms.service.AnswerService;

@RestController
@RequestMapping("/api/answers")
public class AnswerController {
	
	private final AnswerService answerService;

	public AnswerController(AnswerService answerService) {
		this.answerService = answerService;
	}
	
	@PostMapping("/submit")
    public ResponseEntity<Answer> submit(@RequestBody Answer answer) {
        return ResponseEntity.ok(answerService.submitAnswer(answer));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Answer>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(answerService.getByStudent(studentId));
    }
    
    @GetMapping("/attempt/{attemptId}")
    public ResponseEntity<List<Answer>> getByAttempt(@PathVariable Long attemptId) {
        return ResponseEntity.ok(answerService.getByAttempt(attemptId));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
    	answerService.delete(id);
        return ResponseEntity.ok("Deleted");
    }

}
