package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.AuthResponse;
import com.hmi.s_lms.entity.Course;
import com.hmi.s_lms.entity.User;

public interface UserService {
	
	User register(User user, String orgSlug);
	
	User register(User user, String orgSlug, Long batchId);

    AuthResponse login(String email, String password, String orgSlug);

    List<User> getAllUsersByOrg(String orgSlug);

    Optional<User> getUserByIdAndOrg(Long id, String orgSlug);

    User updateUser(User user, Long id, String orgSlug);

    void deleteUser(Long id, String orgSlug);
    
    long countTeachersByOrg(String orgSlug);

	List<Course> countCoursesByOrg(String orgSlug);

	List<Course> getCoursesByOrg(String orgSlug);

	long countStudentsByOrg(String orgSlug);

}
