package com.hmi.s_lms.service;

import com.hmi.s_lms.entity.*;
import com.hmi.s_lms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class InstructorDashboardServiceImpl implements InstructorDashboardService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;
    private final LiveClassRepository liveClassRepository;
    private final AssignmentRepository assignmentRepository;

    public InstructorDashboardServiceImpl(CourseRepository courseRepository,
                                          EnrollmentRepository enrollmentRepository,
                                          SubmissionRepository submissionRepository,
                                          LiveClassRepository liveClassRepository,
                                          AssignmentRepository assignmentRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.submissionRepository = submissionRepository;
        this.liveClassRepository = liveClassRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Override
    public Map<String, Object> getInstructorDashboardData(String orgSlug, String teacherEmail) {
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> stats = new HashMap<>();

        List<Course> teacherCourses = courseRepository.findByTeacherEmailAndOrgSlug(teacherEmail, orgSlug);

        if (teacherCourses.isEmpty()) {
            stats.put("totalCourses", 0);
            stats.put("totalApprovedStudents", 0);
            stats.put("pendingEnrollmentsCount", 0);
            stats.put("pendingGradingCount", 0);
            
            response.put("stats", stats);
            response.put("pendingEnrollments", Collections.emptyList());
            response.put("upcomingLiveClasses", Collections.emptyList());
            response.put("upcomingDeadlines", Collections.emptyList());
            return response;
        }

        List<Long> courseIds = teacherCourses.stream().map(Course::getId).collect(Collectors.toList());
        LocalDateTime now = LocalDateTime.now();

        long totalCourses = teacherCourses.size();
        long totalApprovedStudents = enrollmentRepository.countByCourseIdInAndStatus(courseIds, EnrollmentStatus.Approved);
        long pendingEnrollmentsCount = enrollmentRepository.countByCourseIdInAndStatus(courseIds, EnrollmentStatus.Pending);
        long pendingGradingCount = submissionRepository.countPendingGradingByCourseIds(courseIds);

        stats.put("totalCourses", totalCourses);
        stats.put("totalApprovedStudents", totalApprovedStudents);
        stats.put("pendingEnrollmentsCount", pendingEnrollmentsCount);
        stats.put("pendingGradingCount", pendingGradingCount);
        response.put("stats", stats);

        //Pending Enrollment
        List<Enrollment> pendingRequests = enrollmentRepository.findPendingEnrollmentsByCourseIds(courseIds);
        List<Map<String, Object>> pendingListDto = pendingRequests.stream().map(e -> {
            Map<String, Object> item = new HashMap<>();
            item.put("enrollmentId", e.getId());
            item.put("studentName", e.getStudent().getName());
            item.put("studentEmail", e.getStudent().getEmail());
            item.put("courseTitle", e.getCourse().getTitle());
            item.put("enrolledAt", e.getEnrolledAt());
            return item;
        }).collect(Collectors.toList());
        response.put("pendingEnrollments", pendingListDto);

        //Upcoming Live Classes
        List<LiveClass> liveClasses = liveClassRepository.findUpcomingLiveClassesByCourseIds(courseIds, now);
        List<Map<String, Object>> liveClassesDto = liveClasses.stream().map(l -> {
            Map<String, Object> item = new HashMap<>();
            item.put("liveClassId", l.getId());
            item.put("topic", l.getPost() != null ? l.getPost().getContent() : "Live Class");
            item.put("courseTitle", l.getPost() != null ? l.getPost().getCourse().getTitle() : "");
            item.put("startTime", l.getStartTime());
            item.put("endTime", l.getEndTime());
            item.put("meetingLink", l.getMeetingLink());
            return item;
        }).collect(Collectors.toList());
        response.put("upcomingLiveClasses", liveClassesDto);

        //Upcoming Assignment Deadlines
        List<Assignment> assignments = assignmentRepository.findUpcomingAssignmentsByCourseIds(courseIds, now);
        List<Map<String, Object>> assignmentsDto = assignments.stream().map(a -> {
            Map<String, Object> item = new HashMap<>();
            item.put("assignmentId", a.getId());
            item.put("title", a.getTitle());
            item.put("courseTitle", a.getPost() != null ? a.getPost().getCourse().getTitle() : "");
            item.put("deadline", a.getDeadline());
            item.put("totalMarks", a.getTotalMarks());
            return item;
        }).collect(Collectors.toList());
        response.put("upcomingDeadlines", assignmentsDto);

        return response;
    }

}