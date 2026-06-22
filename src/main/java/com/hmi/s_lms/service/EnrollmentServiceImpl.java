package com.hmi.s_lms.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hmi.s_lms.entity.Enrollment;
import com.hmi.s_lms.entity.EnrollmentStatus;
import com.hmi.s_lms.entity.Notification;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.EnrollmentRepository;

import jakarta.annotation.Nullable;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

	private final EnrollmentRepository enrollmentRepository;
	private final NotificationService notificationService;
	
	public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository, NotificationService notificationService) {
		this.enrollmentRepository = enrollmentRepository;
		this.notificationService = notificationService;
	}

	@Override
	public Enrollment enrollStudent(Enrollment enrollment) {
		enrollment.setStatus(EnrollmentStatus.Pending);
		Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
		
		if (savedEnrollment.getCourse() != null && savedEnrollment.getCourse().getTeacher() != null) {
			User teacher = savedEnrollment.getCourse().getTeacher();
			User student = savedEnrollment.getStudent();
			String courseTitle = savedEnrollment.getCourse().getTitle();
			
			Notification noti = new Notification();
			noti.setUser(teacher);
			noti.setTitle("New Enrollment Request ⏳");
			
			String studentName = (student != null) ? student.getName() : "A student";
			noti.setMessage(studentName + " has requested to join your class: " + courseTitle);
			noti.setIsRead(false);
			noti.setCreatedAt(LocalDateTime.now());
			
			notificationService.create(noti);
		}
		
		return savedEnrollment;
	}

	@Override
	public List<Enrollment> getAllEnrollments() {
		// TODO Auto-generated method stub
		return enrollmentRepository.findAll();
	}

	@Override
	public Optional<Enrollment> getById(Long id) {
		// TODO Auto-generated method stub
		return enrollmentRepository.findById(id);
	}
	
	@Override
	public List<Enrollment> getByBatch(Long batchId) {
		// TODO Auto-generated method stub
		return enrollmentRepository.findByBatchId(batchId);
	}

	@Override
	public List<Enrollment> getByCourse(Long courseId) {
		// TODO Auto-generated method stub
		return enrollmentRepository.findByCourseId(courseId);
	}

	@Override
	@Transactional
	public Enrollment approveEnrollment(Long id) {
	    Enrollment e = enrollmentRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Enrollment not found"));

	    e.setStatus(EnrollmentStatus.Approved);
	    Enrollment approvedEnrollment = enrollmentRepository.save(e);
	    
	    if (approvedEnrollment.getStudent() != null && approvedEnrollment.getCourse() != null) {
	        
	        User student = approvedEnrollment.getStudent();
	        String courseTitle = approvedEnrollment.getCourse().getTitle();
	        
	        Notification noti = new Notification();
			noti.setUser(student);
			noti.setTitle("Enrollment Approved 🎉");
			noti.setMessage("Congratulations! Your request to join '" + courseTitle + "' has been approved.");
			noti.setIsRead(false);
			noti.setCreatedAt(LocalDateTime.now());
	            
            try {
                notificationService.create(noti); 
                System.out.println("🚀 Real-time Noti triggering system processed successfully.");
            } catch (Exception ex) {
                System.err.println("❌ WebSocket broadcast skipped due to network/session mismatch: " + ex.getMessage());
            }
        }
	    
	    return approvedEnrollment;
	}

	@Override
	public void deleteEnrollment(Long id) {
		// TODO Auto-generated method stub
		enrollmentRepository.deleteById(id);
	}
	
	@Override
	public @Nullable Object getByStudent(Long studentId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Transactional
    public Enrollment rejectEnrollment(Long id) {
	 Enrollment e = enrollmentRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Enrollment not found"));

	    e.setStatus(EnrollmentStatus.Reject);
	    Enrollment rejectedEnrollment = enrollmentRepository.save(e);
	    
	    if (rejectedEnrollment.getStudent() != null && rejectedEnrollment.getCourse() != null) {
	        
	        User student = rejectedEnrollment.getStudent();
	        String courseTitle = rejectedEnrollment.getCourse().getTitle();
	        
	        Notification noti = new Notification();
			noti.setUser(student);
			noti.setTitle("Enrollment Reject 🎉");
			noti.setMessage("Sorry ! Your request is rejected.");
			noti.setIsRead(false);
			noti.setCreatedAt(LocalDateTime.now());
	            
            try {
                notificationService.create(noti); 
            } catch (Exception ex) {
                System.err.println("❌ WebSocket broadcast skipped due to network/session mismatch: " + ex.getMessage());
            }
        }
	    
	    return rejectedEnrollment;
    }


}
