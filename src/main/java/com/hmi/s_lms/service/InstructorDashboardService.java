package com.hmi.s_lms.service;

import java.util.Map;

public interface InstructorDashboardService {
	
    Map<String, Object> getInstructorDashboardData(String orgSlug, String teacherEmail);

}