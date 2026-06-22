package com.hmi.s_lms.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hmi.s_lms.entity.Result;
import com.hmi.s_lms.service.ResultService;

@RestController
@RequestMapping("/api/results")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping("/all")
    public ResponseEntity<List<Result>> getAll() {
        return ResponseEntity.ok(resultService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result> getById(@PathVariable Long id) {
        return resultService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Result>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(resultService.getByStudent(studentId));
    }

    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<Result>> getByQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(resultService.getByQuiz(quizId));
    }

    @GetMapping("/attempt/{attemptId}")
    public ResponseEntity<Result> getByAttempt(@PathVariable Long attemptId) {
        return resultService.getByAttempt(attemptId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
    	resultService.delete(id);
        return ResponseEntity.ok("Deleted");
    }
}