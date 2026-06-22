package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.AuthResponse;
import com.hmi.s_lms.entity.Batch;
import com.hmi.s_lms.entity.Course;
import com.hmi.s_lms.entity.Organization;
import com.hmi.s_lms.entity.Role;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.BatchRepository;
import com.hmi.s_lms.repository.CourseRepository;
import com.hmi.s_lms.repository.OrganizationRepository;
import com.hmi.s_lms.repository.UserRepository;
import com.hmi.s_lms.security.JwtUtil;

import jakarta.transaction.Transactional;

@Service
public class UserServiceImpl implements UserService {
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final OrganizationRepository organizationRepository;
	private final CourseRepository courseRepository;
	private final BatchRepository batchRepository;
	
	public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, 
			OrganizationRepository organizationRepository, CourseRepository courseRepository,
			BatchRepository batchRepository) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.organizationRepository = organizationRepository;
		this.courseRepository = courseRepository;
		this.batchRepository = batchRepository;
	}

	@Override
	@Transactional
	public User register(User user, String orgSlug) {
        
        Organization org = organizationRepository.findByName(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found: " + orgSlug));
        
        if (userRepository.findByEmailAndOrgId(user.getEmail(), org.getId()).isPresent()) {
            throw new RuntimeException("Email address already registered in " + orgSlug); 
        }
        
        user.setOrgId(org.getId()); 
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
	
	@Override
	@Transactional
	public User register(User user, String orgSlug, Long batchId) {
        
        Organization org = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
        
        if (userRepository.findByEmailAndOrgId(user.getEmail(), org.getId()).isPresent()) {
            throw new RuntimeException("Email address already registered in " + orgSlug); 
        }
        
        user.setOrgId(org.getId()); 
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        if (batchId != null && user.getRole() == Role.Teacher) {
            Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new RuntimeException("Batch not found with id: " + batchId));
            user.setBatch(batch);
            System.out.println("✅ Batch assigned: " + batch.getName() + " (ID: " + batch.getId() + ")");
        } else {
            System.out.println("⚠️ No batchId provided or user is not a teacher");
        }
        
        User savedUser = userRepository.save(user);
        
        return savedUser;
    }


	@Override
	public AuthResponse login(String email, String password, String orgSlug) {
	    Organization org = organizationRepository.findByName(orgSlug)
	            .orElseThrow(() -> new RuntimeException("Organization not found: " + orgSlug));

	    User user = userRepository.findByEmailAndOrgId(email, org.getId())
	            .orElseThrow(() -> new RuntimeException("Access Denied: You do not belong to " + orgSlug)); 

	    if (!passwordEncoder.matches(password, user.getPassword())) {
	        throw new RuntimeException("email or password wrong");
	    }

	    String token = JwtUtil.generateToken(user.getEmail(), user.getRole().name());

	    return new AuthResponse(
	            token,
	            user.getId(),
	            user.getName(),
	            user.getEmail(),
	            user.getRole().name(),
	            user.getProfileImg(),
	            user.getOrgId(),
	            org.getType().name()
	    );
	}

	@Override
	public List<User> getAllUsersByOrg(String orgSlug) {
		Organization org = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
        return userRepository.findByOrgId(org.getId());
	}

	@Override
	public Optional<User> getUserByIdAndOrg(Long id, String orgSlug) {
		Organization org = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
        
        return userRepository.findById(id)
                .filter(user -> user.getOrgId().equals(org.getId()));
	}

	@Override
	public User updateUser(User user, Long id, String orgSlug) {
		// TODO Auto-generated method stub
		User old = getUserByIdAndOrg(id, orgSlug)
                .orElseThrow(() -> new RuntimeException("User not found or access denied in " + orgSlug));

        old.setName(user.getName());
        if (user.getProfileImg() != null) {
            old.setProfileImg(user.getProfileImg());
        }

        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            old.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        return userRepository.save(old);
	}

	@Override
	public void deleteUser(Long id, String orgSlug) {
		// TODO Auto-generated method stub
		User user = getUserByIdAndOrg(id, orgSlug)
                .orElseThrow(() -> new RuntimeException("User not found or access denied in " + orgSlug));
        
        userRepository.delete(user);
	}

	@Override
	public long countTeachersByOrg(String orgSlug) {
		Organization org = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
        return userRepository.countByRoleAndOrgId(Role.Teacher, org.getId());
	}

	@Override
	public List<Course> countCoursesByOrg(String orgSlug) {
		Organization org = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
		
		return courseRepository.findByOrganizationId(org.getId());
	}

	@Override
	public List<Course> getCoursesByOrg(String orgSlug) {
		Organization org = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
		
		return courseRepository.findByOrganizationId(org.getId());
	}

	@Override
	public long countStudentsByOrg(String orgSlug) {
		Organization org = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
        return userRepository.countByRoleAndOrgId(Role.Student, org.getId());
	}

}
