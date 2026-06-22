package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Assignment;

public interface AssignmentService {
	
	Assignment createAssignment(Assignment assignment);

    List<Assignment> getAll();

    Optional<Assignment> getById(Long id);

    Assignment updateAssignment(Assignment assignment, Long id);

    void deleteAssignment(Long id);

}
