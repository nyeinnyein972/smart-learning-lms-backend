package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Assignment;
import com.hmi.s_lms.repository.AssignmentRepository;

@Service
public class AssignmentServiceImpl implements AssignmentService {
	
	private final AssignmentRepository assignmentRepository;

    public AssignmentServiceImpl(AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }

	@Override
	public Assignment createAssignment(Assignment assignment) {
		// TODO Auto-generated method stub
		return assignmentRepository.save(assignment);
	}

	@Override
	public List<Assignment> getAll() {
		// TODO Auto-generated method stub
		return assignmentRepository.findAll();
	}

	@Override
	public Optional<Assignment> getById(Long id) {
		// TODO Auto-generated method stub
		return assignmentRepository.findById(id);
	}

	@Override
	public Assignment updateAssignment(Assignment assignment, Long id) {
		// TODO Auto-generated method stub
		Assignment old = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        old.setTitle(assignment.getTitle());
        old.setTotalMarks(assignment.getTotalMarks());
        old.setDeadline(assignment.getDeadline());
        old.setPost(assignment.getPost());
        old.setAllowFileUpload(assignment.getAllowFileUpload());

        return assignmentRepository.save(old);
	}

	@Override
	public void deleteAssignment(Long id) {
		// TODO Auto-generated method stub
		assignmentRepository.deleteById(id);
	}

}
