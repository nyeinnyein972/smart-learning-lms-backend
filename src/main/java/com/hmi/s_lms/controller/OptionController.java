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

import com.hmi.s_lms.entity.Option;
import com.hmi.s_lms.service.OptionService;

@RestController
@RequestMapping("/api/options")
public class OptionController {
	
	private final OptionService optionService;

    public OptionController(OptionService optionService) {
        this.optionService = optionService;
    }

    @PostMapping("/create")
    public ResponseEntity<Option> create(@RequestBody Option option) {
        return ResponseEntity.ok(optionService.create(option));
    }

    @GetMapping("/question/{questionId}")
    public ResponseEntity<List<Option>> getByQuestion(@PathVariable Long questionId) {
        return ResponseEntity.ok(optionService.getByQuestion(questionId));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Option> update(@RequestBody Option option,
                                         @PathVariable Long id) {
        return ResponseEntity.ok(optionService.update(option, id));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
    	optionService.delete(id);
        return ResponseEntity.ok("Deleted");
    }

}
