package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Batch;
import com.hmi.s_lms.entity.Course;
import com.hmi.s_lms.entity.Organization;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.BatchRepository;
import com.hmi.s_lms.repository.CourseRepository;
import com.hmi.s_lms.repository.OrganizationRepository;
import com.hmi.s_lms.repository.UserRepository;

@Service
public class CourseServiceImpl implements CourseService {
	
	private final CourseRepository courseRepository;
	private final OrganizationRepository organizationRepository;
    private final BatchRepository batchRepository;
    private final UserRepository userRepository;

	public CourseServiceImpl(CourseRepository courseRepository, OrganizationRepository organizationRepository,
			BatchRepository batchRepository, UserRepository userRepository) {
		super();
		this.courseRepository = courseRepository;
		this.organizationRepository = organizationRepository;
		this.batchRepository = batchRepository;
		this.userRepository = userRepository;
	}

	@Override
	public Course createCourse(Course course) {
		// TODO Auto-generated method stub
		return courseRepository.save(course);
	}
	
	@Override
    public Course createCourse(Course course, String orgSlug) {
        Organization organization = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
        
        if (course.getBatch() != null && course.getBatch().getId() != null) {
            Batch batch = batchRepository.findById(course.getBatch().getId())
                    .orElse(null);
            course.setBatch(batch);
        }
        
        if (course.getTeacher() != null && course.getTeacher().getId() != null) {
            User teacher = userRepository.findById(course.getTeacher().getId())
                    .orElse(null);
            course.setTeacher(teacher);
        }
        
        course.setOrganization(organization);
        
        return courseRepository.save(course);
    }


	@Override
	public List<Course> getAllCourses() {
		// TODO Auto-generated method stub
		return courseRepository.findAll();
	}
	
	@Override
    public List<Course> getAllCourses(String orgSlug) {
        return courseRepository.findByOrganizationSlug(orgSlug);
    }

	@Override
	public Optional<Course> getCourseById(Long id) {
		// TODO Auto-generated method stub
		return courseRepository.findById(id);
	}

	@Override
	public Course updateCourse(Course course, Long id) {
		// TODO Auto-generated method stub
		Course old = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        old.setTitle(course.getTitle());
        old.setDescription(course.getDescription());
        old.setJoinCode(course.getJoinCode());
        old.setBatch(course.getBatch());
        old.setTeacher(course.getTeacher());
        old.setOrganization(course.getOrganization());

        return courseRepository.save(old);
	}

	@Override
	public void deleteCourse(Long id) {
		// TODO Auto-generated method stub
		courseRepository.deleteById(id);
	}

	@Override
	public Course getCourseByJoinCode(String joinCode) {
		// TODO Auto-generated method stub
		return courseRepository.findByJoinCode(joinCode);
	}

	@Override
	public List<Course> findByOrganizationId(Long orgId) {
		// TODO Auto-generated method stub
		return courseRepository.findByOrganizationId(orgId);
	}

	@Override
	public List<Course> getCoursesByOrganizationSlug(String slug) {
		// TODO Auto-generated method stub
		return courseRepository.findByOrganizationSlug(slug);
	}

	@Override
	public Optional<Course> getCourseByJoinCodeAndOrgId(String joinCode, Long orgId) {
		// TODO Auto-generated method stub
		return courseRepository.findByJoinCodeAndOrganizationId(joinCode, orgId);
	}

	@Override
    public List<Course> getCoursesByTeacherEmailAndOrgSlug(String teacherEmail, String orgSlug) {
        List<Course> courses = courseRepository.findByTeacherEmailAndOrgSlug(teacherEmail, orgSlug);
        if (courses.isEmpty()) {
            throw new RuntimeException("No courses found for teacher with email: " + teacherEmail + " in organization: " + orgSlug);
        }
        return courses;
    }

	@Override
	public List<Course> findByBatchId(Long batchId) {
		// TODO Auto-generated method stub
		return courseRepository.findByBatchId(batchId);
	}

}
