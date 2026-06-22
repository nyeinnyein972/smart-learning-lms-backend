package com.hmi.s_lms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hmi.s_lms.entity.Role;
import com.hmi.s_lms.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
	
	Optional<User> findByEmail(String email);
	
    Optional<User> findByEmailAndOrgId(String email, Long orgId);
    
    List<User> findByOrgId(Long orgId);
    
    List<User> findByOrgIdAndRole(Long orgId, Role role);
    	
	Optional<User> findByIdAndOrgId(Long id, Long orgId);
    
    long countByRoleAndOrgId(Role role, Long orgId);
    
    List<User> findByRole(Role role);
	
	@Query("SELECT u FROM User u WHERE u.orgId = :orgId AND u.role = :role ORDER BY u.createdAt DESC")
	List<User> findStudentsByOrgIdAndRole(@Param("orgId") Long orgId, @Param("role") Role role);
	
	@Query("SELECT u FROM User u WHERE u.orgId = :orgId AND u.role = :role AND LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%'))")
	List<User> searchStudentsByOrgIdAndRole(@Param("orgId") Long orgId, @Param("role") Role role, @Param("search") String search);
	
	List<User> findAllByIdIn(List<Long> ids);
	 
	List<User> findByIdInAndRole(List<Long> ids, Role role);

}
