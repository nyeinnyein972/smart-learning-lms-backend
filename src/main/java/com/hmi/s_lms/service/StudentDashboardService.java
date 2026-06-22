package com.hmi.s_lms.service;

import java.util.List;
import java.util.Map;

public interface StudentDashboardService {
    
    Map<String, Object> getStudentDashboardData(String orgSlug, String studentEmail);

    Map<String, Object> getStudentEnrollmentsWithBatch(String studentEmail, Object orgId);
    
    Map<String, Object> getBatchEnrollmentStats(Long batchId);

	List<Map<String, Object>> getEnrollmentsByBatchId(Long batchId);

	List<Map<String, Object>> getStudentsByBatchId(Long batchId);
    
	Map<String, Object> joinClassViaCode(String orgSlug, String email, String joinCode, String joinType);

}