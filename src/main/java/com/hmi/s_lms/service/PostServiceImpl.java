package com.hmi.s_lms.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hmi.s_lms.entity.Assignment;
import com.hmi.s_lms.entity.Course;
import com.hmi.s_lms.entity.Enrollment;
import com.hmi.s_lms.entity.EnrollmentStatus;
import com.hmi.s_lms.entity.Notification;
import com.hmi.s_lms.entity.Post;
import com.hmi.s_lms.entity.PostType;
import com.hmi.s_lms.entity.User;
import com.hmi.s_lms.repository.CourseRepository;
import com.hmi.s_lms.repository.EnrollmentRepository;
import com.hmi.s_lms.repository.NotificationRepository;
import com.hmi.s_lms.repository.PostRepository;

@Service
public class PostServiceImpl implements PostService {
	
	private final PostRepository postRepository;
	private final CourseRepository courseRepository;
	private final NotificationRepository notificationRepository;
	private final EnrollmentRepository enrollmentRepository;
	private final GoogleCalendarService googleCalendarService;

	public PostServiceImpl(PostRepository postRepository, CourseRepository courseRepository,
			NotificationRepository notificationRepository, EnrollmentRepository enrollmentRepository,
			GoogleCalendarService googleCalendarService) {
		super();
		this.postRepository = postRepository;
		this.courseRepository = courseRepository;
		this.notificationRepository = notificationRepository;
		this.enrollmentRepository = enrollmentRepository;
		this.googleCalendarService = googleCalendarService;
	}

	@Override
	@Transactional
	public Post createPost(Post post) {
		return createPostWithMeet(post, null);
	}
	
	@Transactional
	public Post createPostWithMeet(Post post, String accessToken) {
		
		if (post.getType() == null) {
			throw new RuntimeException("Post type cannot be null");
		}

		switch (post.getType()) {
			
			case Assignment:
				if (post.getAssignment() != null) {
					post.setAssignment(post.getAssignment());
					post.setLiveClass(null);
				} else {
					throw new RuntimeException("Assignment details are required for ASSIGNMENT type post!");
				}
				break;

			case Live:
				if (post.getLiveClass() != null) {

					if (accessToken != null && !accessToken.isEmpty()) {
						try {
							DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss+06:30");
							String formattedStart = post.getLiveClass().getStartTime().format(formatter);
							String formattedEnd = post.getLiveClass().getEndTime().format(formatter);
							
							String title = post.getContent() != null && !post.getContent().trim().isEmpty() 
									? post.getContent() : "LMS Live Class Meeting";

							String meetLink = googleCalendarService.createGoogleMeetLink(accessToken, title, formattedStart, formattedEnd);
							post.getLiveClass().setMeetingLink(meetLink);
						} catch (Exception e) {
							throw new RuntimeException("Buils Google Meet Link fail! " + e.getMessage());
						}
					}
					
					post.setLiveClass(post.getLiveClass());
					post.setAssignment(null);
				} else {
					throw new RuntimeException("Live class details are required for LIVE type post!");
				}
				break;

			case Announcement:
			case Quiz:
				post.setAssignment(null);
				post.setLiveClass(null);
				break;

			default:
				throw new RuntimeException("Unsupported Post Type");
		}

		Post savedPost = postRepository.save(post);

		Course course = courseRepository.findById(post.getCourse().getId())
				.orElseThrow(() -> new RuntimeException("Course not found"));
		
		List<Enrollment> enrollments = enrollmentRepository.findByCourseId(course.getId());
		
		if (enrollments != null && !enrollments.isEmpty()) {
			for (Enrollment enrollment : enrollments) {
				if (enrollment.getStatus() == EnrollmentStatus.Approved) {
					User student = enrollment.getStudent();

					Notification noti = new Notification();
					noti.setTitle("New " + savedPost.getType() + " Alert! 📢");
					
					String contentSnippet = savedPost.getContent() != null && savedPost.getContent().length() > 40 
							? savedPost.getContent().substring(0, 40) + "..." 
							: (savedPost.getContent() != null ? savedPost.getContent() : "");
					
					noti.setMessage("A new " + savedPost.getType().toString().toLowerCase() + " has been posted in " + course.getTitle() + ": \"" + contentSnippet + "\"");
					noti.setIsRead(false);
					noti.setCreatedAt(LocalDateTime.now());
					noti.setUser(student);

					notificationRepository.save(noti);
				}
			}
		}
        return savedPost;
    }

	@Override
	public List<Post> getAllPosts() {
		// TODO Auto-generated method stub
		return postRepository.findAll();
	}

	@Override
	public Optional<Post> getById(Long id) {
		// TODO Auto-generated method stub
		return postRepository.findById(id);
	}
	
	@Override
	public List<Post> getByTeacherEmailAndOrgSlug(String email, String orgSlug) {
		return postRepository.findPostsByTeacherEmailAndOrgSlug(email, orgSlug);
	}

	@Override
	public List<Post> getByCourse(Long courseId) {
		// TODO Auto-generated method stub
		return postRepository.findByCourseIdOrderByIdDesc(courseId);
	}

	@Override
	@Transactional
	public Post updatePost(Post post, Long id) {
		return updatePostWithMeet(post, id, null);
	}
	
	@Transactional
	public Post updatePostWithMeet(Post post, Long id, String accessToken) {

		Post old = postRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Post not found"));

	    old.setContent(post.getContent());
	    old.setType(post.getType());
	    old.setQuiz(post.getQuiz());

	    if (post.getCourse() != null) {
	        old.setCourse(post.getCourse());
	    }
	    if (post.getTeacher() != null) {
	        old.setTeacher(post.getTeacher());
	    }

	    if (post.getType() == PostType.Assignment && post.getAssignment() != null) {
	        Assignment newAssignmentData = post.getAssignment();
	        
	        if (old.getAssignment() != null) {
	            Assignment oldAssignment = old.getAssignment();
	            oldAssignment.setTitle(newAssignmentData.getTitle());
	            oldAssignment.setDeadline(newAssignmentData.getDeadline());
	            oldAssignment.setTotalMarks(newAssignmentData.getTotalMarks());
	            oldAssignment.setAllowFileUpload(newAssignmentData.getAllowFileUpload());
	        } else {
	            newAssignmentData.setPost(old);
	            old.setAssignment(newAssignmentData);
	        }
	        old.setLiveClass(null);
	        
	    } else if (post.getType() == PostType.Live && post.getLiveClass() != null) {
	        if (old.getLiveClass() != null) {
	        	
	        	if (accessToken != null && !accessToken.isEmpty()) {
	        		try {
	        			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss+06:30");
						String formattedStart = post.getLiveClass().getStartTime().format(formatter);
						String formattedEnd = post.getLiveClass().getEndTime().format(formatter);
						
						String title = post.getContent() != null && !post.getContent().trim().isEmpty() 
								? post.getContent() : "LMS Live Class Meeting (Updated)";

						String newMeetLink = googleCalendarService.createGoogleMeetLink(accessToken, title, formattedStart, formattedEnd);
						old.getLiveClass().setMeetingLink(newMeetLink);
					} catch (Exception e) {
						throw new RuntimeException("New Google Meet is not successfully! " + e.getMessage());
					}
	        	} else {
	                if (old.getLiveClass().getMeetingLink() != null && !old.getLiveClass().getMeetingLink().isEmpty()) {
	                } else {
	                    old.getLiveClass().setMeetingLink(post.getLiveClass().getMeetingLink());
	                }
	            }
	            
	            old.getLiveClass().setStartTime(post.getLiveClass().getStartTime());
	            old.getLiveClass().setEndTime(post.getLiveClass().getEndTime());
	        } else {
	            post.getLiveClass().setPost(old);
	            old.setLiveClass(post.getLiveClass());
	        }
	        old.setAssignment(null);
	    } else {
	        old.setAssignment(null);
	        old.setLiveClass(null);
	        
	        if (post.getType() != PostType.Quiz) {
	        	old.setQuiz(null);
			}
	    }

	    return postRepository.save(old);
	}

	@Override
	public void deletePost(Long id) {
		// TODO Auto-generated method stub
		postRepository.deleteById(id);
	}

	@Override
	public List<Post> getByOrganization(Long orgId) {
		// TODO Auto-generated method stub
		return postRepository.findByCourseOrganizationId(orgId);
	}

}
