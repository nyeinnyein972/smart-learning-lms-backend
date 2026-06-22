package com.hmi.s_lms.service;

import java.util.List;

import com.hmi.s_lms.entity.Progress;

public interface ProgressService {
	
	Progress markComplete(Long studentId, Long lessonId);

    List<Progress> getStudentProgress(Long studentId);

}
