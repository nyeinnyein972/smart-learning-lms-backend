package com.hmi.s_lms.service;

import com.hmi.s_lms.entity.*;
import com.hmi.s_lms.repository.OrganizationRepository;
import com.hmi.s_lms.repository.UserRepository;
import com.hmi.s_lms.repository.BatchRepository;
import com.hmi.s_lms.repository.EnrollmentRepository;
import com.hmi.s_lms.repository.PostRepository;
import com.hmi.s_lms.repository.QuizAttemptRepository;
import com.hmi.s_lms.repository.SubmissionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class StudentDashboardServiceImpl implements StudentDashboardService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final PostRepository postRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final SubmissionRepository submissionRepository;
    private final BatchRepository batchRepository;

    public StudentDashboardServiceImpl(UserRepository userRepository, 
            OrganizationRepository organizationRepository, 
            EnrollmentRepository enrollmentRepository,
            CourseService courseService,
            PostRepository postRepository,
            QuizAttemptRepository quizAttemptRepository,
            SubmissionRepository submissionRepository, 
            EnrollmentService enrollmentService, 
            BatchRepository batchRepository) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseService = courseService;
        this.postRepository = postRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.submissionRepository = submissionRepository;
        this.enrollmentService = enrollmentService;
        this.batchRepository = batchRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStudentDashboardData(String orgSlug, String studentEmail) {
        
        Organization org = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));

        User student = userRepository.findByEmailAndOrgId(studentEmail, org.getId())
                .orElseThrow(() -> new RuntimeException("Student profile mismatch in " + org.getName()));
        
        Map<String, Object> response = new HashMap<>();

        List<Enrollment> approvedEnrollments = enrollmentRepository.findByStudentIdAndStatus(student.getId(), EnrollmentStatus.Approved);
        List<Map<String, Object>> enrolledCourses = new ArrayList<>();
        
        List<Long> approvedCourseIds = new ArrayList<>();
        
        for (Enrollment env : approvedEnrollments) {
            Course course = env.getCourse();
            if (course != null) {
                approvedCourseIds.add(course.getId());
                
                Map<String, Object> cMap = new HashMap<>();
                cMap.put("id", course.getId());
                cMap.put("title", course.getTitle());
                cMap.put("description", course.getDescription());
                cMap.put("joinCode", course.getJoinCode());
                
                // Add batch info if exists
                if (env.getBatch() != null) {
                    cMap.put("batchId", env.getBatch().getId());
                    cMap.put("batchName", env.getBatch().getName());
                    cMap.put("enrollmentType", "BATCH");
                } else {
                    cMap.put("enrollmentType", "SINGLE");
                }
                
                enrolledCourses.add(cMap);
            }
        }

        List<Map<String, Object>> todoList = new ArrayList<>();
        List<Map<String, Object>> upcomingLives = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        if (!approvedCourseIds.isEmpty()) {
            List<Post> allPosts = postRepository.findByCourseIdIn(approvedCourseIds);
            
            for (Post post : allPosts) {
                Course course = post.getCourse();
                if (course == null) continue;

                if (post.getType() == PostType.Assignment && post.getAssignment() != null) {
                    Assignment assign = post.getAssignment();
                    boolean assignmentSubmitted = submissionRepository.existsByAssignmentIdAndStudentId(assign.getId(), student.getId());

                    if (!assignmentSubmitted) {
                        Map<String, Object> todo = new HashMap<>();
                        todo.put("courseId", course.getId());
                        todo.put("courseTitle", course.getTitle());
                        todo.put("type", "ASSIGNMENT");
                        todo.put("title", assign.getTitle());
                        todo.put("deadline", assign.getDeadline().toString());
                        todoList.add(todo);
                    }
                } else if (post.getType() == PostType.Quiz && post.getQuiz() != null) {
                    Quiz quiz = post.getQuiz();

                    boolean alreadySubmitted = quizAttemptRepository.existsByQuizIdAndStudentIdAndStatusIn(
                            quiz.getId(), 
                            student.getId(), 
                            List.of(AttemptStatus.SUBMITTED, AttemptStatus.TIME_UP)
                        );
                    
                    if (!alreadySubmitted) {
                        Map<String, Object> todo = new HashMap<>();
                        todo.put("courseId", course.getId());
                        todo.put("courseTitle", course.getTitle());
                        todo.put("type", "QUIZ");
                        todo.put("title", quiz.getTitle());
                        
                        todo.put("deadline", post.getCreatedAt().plusDays(2).toString()); 
                        todoList.add(todo);
                    }
                }

                if (post.getType() == PostType.Live && post.getLiveClass() != null) {
                    LiveClass live = post.getLiveClass();
                    if (live.getStartTime() != null && live.getEndTime().isAfter(now)) {
                        Map<String, Object> liveMap = new HashMap<>();
                        liveMap.put("courseId", course.getId());
                        liveMap.put("courseTitle", course.getTitle());
                        
                        String topic = post.getContent() != null && !post.getContent().trim().isEmpty()
                                ? post.getContent().split("\n")[0] : "Live Training Session";
                        
                        liveMap.put("topic", topic);
                        liveMap.put("startTime", live.getStartTime().toString());
                        liveMap.put("endTime", live.getEndTime().toString());
                        liveMap.put("meetingLink", live.getMeetingLink());
                        upcomingLives.add(liveMap);
                    }
                }
            }
        }

        todoList.sort((a, b) -> a.get("deadline").toString().compareTo(b.get("deadline").toString()));
        upcomingLives.sort((a, b) -> a.get("startTime").toString().compareTo(b.get("startTime").toString()));

        List<Enrollment> pendingEnrollments = enrollmentRepository.findByStudentIdAndStatus(student.getId(), EnrollmentStatus.Pending);
        List<Map<String, Object>> pendingClasses = new ArrayList<>();
        
        for (Enrollment env : pendingEnrollments) {
            Course course = env.getCourse();
            if (course != null) {
                Map<String, Object> pMap = new HashMap<>();
                pMap.put("id", course.getId());
                pMap.put("className", course.getTitle());
                pMap.put("teacher", course.getTeacher() != null ? course.getTeacher().getName() : "Assigned Lecturer");
                
                if (env.getBatch() != null) {
                    pMap.put("batchId", env.getBatch().getId());
                    pMap.put("batchName", env.getBatch().getName());
                    pMap.put("enrollmentType", "BATCH");
                } else {
                    pMap.put("enrollmentType", "SINGLE");
                }
                
                pendingClasses.add(pMap);
            }
        }

        response.put("courses", enrolledCourses);
        response.put("pendingClasses", pendingClasses);
        response.put("todoList", todoList);
        response.put("upcomingLives", upcomingLives);

        return response;
    }

    @Override
    @Transactional
    public Map<String, Object> joinClassViaCode(String orgSlug, String studentEmail, String joinCode, String joinType) {
        if (joinCode == null || joinCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Enrollment code cannot be empty!");
        }

        Organization org = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));

        User student = userRepository.findByEmailAndOrgId(studentEmail, org.getId())
                .orElseThrow(() -> new RuntimeException("Access denied."));
        
        String code = joinCode.trim().toUpperCase();
     
        if (joinType == null || joinType.equals("class")) {
            Optional<Course> courseOpt = courseService.getCourseByJoinCodeAndOrgId(code, org.getId());
            if (courseOpt.isPresent()) {
                Course course = courseOpt.get();
                
                Optional<Enrollment> existingEnrollment = enrollmentRepository
                        .findByStudentIdAndCourseId(student.getId(), course.getId());
                
                if (existingEnrollment.isPresent()) {
                    Enrollment existing = existingEnrollment.get();
                    if (existing.getStatus() == EnrollmentStatus.Pending) {
                        throw new RuntimeException("You have already requested to join this class. Please wait for teacher approval.");
                    } else {
                        throw new RuntimeException("You are already an active student of this classroom.");
                    }
                }

                Enrollment newEnrollment = new Enrollment(course, student);
                newEnrollment.setEnrolledAt(LocalDateTime.now());
                
                enrollmentService.enrollStudent(newEnrollment); 

                return Map.of(
                    "success", true, 
                    "message", "Request submitted! Waiting for teacher's approval.",
                    "enrollmentType", "SINGLE",
                    "courseId", course.getId(),
                    "courseTitle", course.getTitle()
                );
            }
        }
        
        if (joinType == null || joinType.equals("batch")) {
            Optional<Batch> batchOpt = batchRepository.findByJoinCode(code);
            if (batchOpt.isPresent()) {
                Batch batch = batchOpt.get();
                
                if (!batch.getOrganization().getId().equals(org.getId())) {
                    throw new RuntimeException("Invalid Code! No batch found with this code in " + orgSlug);
                }

                List<Course> batchCourses = courseService.findByBatchId(batch.getId());
                if (batchCourses.isEmpty()) {
                    throw new RuntimeException("No courses are currently available in this batch.");
                }

                int successfullyEnrolledCount = 0;
                List<String> enrolledCourseNames = new ArrayList<>();
                List<Long> enrolledCourseIds = new ArrayList<>();
                
                for (Course bCourse : batchCourses) {
                    Optional<Enrollment> existingEnrollment = enrollmentRepository
                            .findByStudentIdAndCourseId(student.getId(), bCourse.getId());
                    
                    if (!existingEnrollment.isPresent()) {
                        Enrollment newEnrollment = new Enrollment(bCourse, student, batch);
                        newEnrollment.setEnrolledAt(LocalDateTime.now());
                        
                        enrollmentService.enrollStudent(newEnrollment);
                        successfullyEnrolledCount++;
                        enrolledCourseNames.add(bCourse.getTitle());
                        enrolledCourseIds.add(bCourse.getId());
                    }
                }

                if (successfullyEnrolledCount == 0) {
                    throw new RuntimeException("You have already requested or joined all courses in this batch.");
                }

                return Map.of(
                    "success", true, 
                    "message", "Request submitted for " + successfullyEnrolledCount + " courses in the batch!",
                    "enrollmentType", "BATCH",
                    "batchId", batch.getId(),
                    "batchName", batch.getName(),
                    "enrolledCourses", enrolledCourseNames,
                    "enrolledCourseIds", enrolledCourseIds,
                    "totalCourses", successfullyEnrolledCount
                );
            }
        }
     
        throw new RuntimeException("Invalid Code! No course or batch found with this code in " + orgSlug);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStudentEnrollmentsWithBatch(String studentEmail, Object orgIdObj) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Long orgId = null;
            if (orgIdObj == null) {
                throw new RuntimeException("Organization ID is required");
            } else if (orgIdObj instanceof Long) {
                orgId = (Long) orgIdObj;
            } else if (orgIdObj instanceof Integer) {
                orgId = ((Integer) orgIdObj).longValue();
            } else if (orgIdObj instanceof String) {
                try {
                    orgId = Long.parseLong((String) orgIdObj);
                } catch (NumberFormatException e) {
                    throw new RuntimeException("Invalid organization ID format: " + orgIdObj);
                }
            } else {
                throw new RuntimeException("Invalid organization ID type: " + orgIdObj.getClass().getName());
            }

            User student = userRepository.findByEmailAndOrgId(studentEmail, orgId)
                    .orElseThrow(() -> new RuntimeException("Student not found with email: " + studentEmail));

            List<Enrollment> enrollments = enrollmentRepository.findByStudentIdWithBatch(student.getId());
            
            List<Map<String, Object>> singleEnrollments = new ArrayList<>();
            Map<Long, Map<String, Object>> batchEnrollmentsMap = new HashMap<>();
            
            for (Enrollment enrollment : enrollments) {
                Course course = enrollment.getCourse();
                if (course == null) continue;
                
                Map<String, Object> courseInfo = new HashMap<>();
                courseInfo.put("courseId", course.getId());
                courseInfo.put("courseTitle", course.getTitle());
                courseInfo.put("courseDescription", course.getDescription() != null ? course.getDescription() : "");
                courseInfo.put("joinCode", course.getJoinCode());
                courseInfo.put("status", enrollment.getStatus().toString());
                courseInfo.put("enrolledAt", enrollment.getEnrolledAt());
                courseInfo.put("enrollmentId", enrollment.getId());
                
                if (course.getTeacher() != null) {
                    Map<String, Object> teacherInfo = new HashMap<>();
                    teacherInfo.put("id", course.getTeacher().getId());
                    teacherInfo.put("name", course.getTeacher().getName());
                    teacherInfo.put("email", course.getTeacher().getEmail());
                    courseInfo.put("teacher", teacherInfo);
                }
                
                if (enrollment.getBatch() != null) {
                    Long batchId = enrollment.getBatch().getId();
                    
                    if (!batchEnrollmentsMap.containsKey(batchId)) {
                        Map<String, Object> batchInfo = new HashMap<>();
                        batchInfo.put("batchId", batchId);
                        batchInfo.put("batchName", enrollment.getBatch().getName());
                        batchInfo.put("batchYear", enrollment.getBatch().getYear());
                        batchInfo.put("batchJoinCode", enrollment.getBatch().getJoinCode());
                        batchInfo.put("enrolledAt", enrollment.getEnrolledAt());
                        batchInfo.put("courses", new ArrayList<Map<String, Object>>());
                        batchInfo.put("totalCourses", 0);
                        batchInfo.put("enrollmentType", "BATCH");
                        batchEnrollmentsMap.put(batchId, batchInfo);
                    }
                    
                    Map<String, Object> batchCourseInfo = new HashMap<>(courseInfo);
                    ((List<Map<String, Object>>) batchEnrollmentsMap.get(batchId).get("courses")).add(batchCourseInfo);
                    
                    int totalCourses = (int) batchEnrollmentsMap.get(batchId).get("totalCourses");
                    batchEnrollmentsMap.get(batchId).put("totalCourses", totalCourses + 1);
                    
                } else {
                    courseInfo.put("enrollmentType", "SINGLE");
                    singleEnrollments.add(courseInfo);
                }
            }
            
            List<Map<String, Object>> batchEnrollments = new ArrayList<>(batchEnrollmentsMap.values());
            
            batchEnrollments.sort((a, b) -> {
                String nameA = (String) a.get("batchName");
                String nameB = (String) b.get("batchName");
                return nameA.compareToIgnoreCase(nameB);
            });
            
            singleEnrollments.sort((a, b) -> {
                String titleA = (String) a.get("courseTitle");
                String titleB = (String) b.get("courseTitle");
                return titleA.compareToIgnoreCase(titleB);
            });
            
            result.put("studentId", student.getId());
            result.put("studentName", student.getName());
            result.put("studentEmail", student.getEmail());
            result.put("singleEnrollments", singleEnrollments);
            result.put("batchEnrollments", batchEnrollments);
            result.put("totalSingleEnrollments", singleEnrollments.size());
            result.put("totalBatchEnrollments", batchEnrollments.size());
            result.put("totalEnrollments", singleEnrollments.size() + batchEnrollments.size());
            result.put("success", true);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getBatchEnrollmentStats(Long batchId) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            Batch batch = batchRepository.findById(batchId)
                    .orElseThrow(() -> new RuntimeException("Batch not found with id: " + batchId));
            
            List<Enrollment> batchEnrollments = enrollmentRepository.findByBatchIdAndStatus(batchId, EnrollmentStatus.Approved);
            
            stats.put("batchId", batchId);
            stats.put("batchName", batch.getName());
            stats.put("batchYear", batch.getYear());
            stats.put("totalEnrolled", batchEnrollments.size());
            stats.put("success", true);
            
            // Get unique students count
            Set<Long> studentIds = new HashSet<>();
            List<Map<String, Object>> studentDetails = new ArrayList<>();
            
            for (Enrollment enrollment : batchEnrollments) {
                Long studentId = enrollment.getStudent().getId();
                if (!studentIds.contains(studentId)) {
                    studentIds.add(studentId);
                    
                    Map<String, Object> studentInfo = new HashMap<>();
                    studentInfo.put("id", studentId);
                    studentInfo.put("name", enrollment.getStudent().getName());
                    studentInfo.put("email", enrollment.getStudent().getEmail());
                    studentDetails.add(studentInfo);
                }
            }
            
            stats.put("uniqueStudents", studentIds.size());
            stats.put("studentDetails", studentDetails);
            
            Map<String, Object> courseEnrollmentCount = new HashMap<>();
            for (Enrollment enrollment : batchEnrollments) {
                String courseTitle = enrollment.getCourse().getTitle();
                Long courseId = enrollment.getCourse().getId();
                String key = courseId + " - " + courseTitle;
                
                if (!courseEnrollmentCount.containsKey(key)) {
                    Map<String, Object> courseInfo = new HashMap<>();
                    courseInfo.put("courseId", courseId);
                    courseInfo.put("courseTitle", courseTitle);
                    courseInfo.put("count", 0);
                    courseInfo.put("students", new ArrayList<Map<String, Object>>());
                    courseEnrollmentCount.put(key, courseInfo);
                }
                
                Map<String, Object> courseInfo = (Map<String, Object>) courseEnrollmentCount.get(key);
                courseInfo.put("count", (int) courseInfo.get("count") + 1);
                
                // Add student to course
                Map<String, Object> studentInfo = new HashMap<>();
                studentInfo.put("id", enrollment.getStudent().getId());
                studentInfo.put("name", enrollment.getStudent().getName());
                studentInfo.put("email", enrollment.getStudent().getEmail());
                ((List<Map<String, Object>>) courseInfo.get("students")).add(studentInfo);
            }
            
            stats.put("courseEnrollmentDetails", new ArrayList<>(courseEnrollmentCount.values()));
            
        } catch (Exception e) {
            stats.put("success", false);
            stats.put("message", e.getMessage());
            e.printStackTrace();
        }
        
        return stats;
    }

    @Override
    public List<Map<String, Object>> getEnrollmentsByBatchId(Long batchId) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        try {
            List<Enrollment> enrollments = enrollmentRepository.findByBatchIdWithStudent(batchId);
            
            for (Enrollment enrollment : enrollments) {
                Map<String, Object> enrollmentInfo = new HashMap<>();
                enrollmentInfo.put("enrollmentId", enrollment.getId());
                enrollmentInfo.put("studentId", enrollment.getStudent().getId());
                enrollmentInfo.put("studentName", enrollment.getStudent().getName());
                enrollmentInfo.put("studentEmail", enrollment.getStudent().getEmail());
                enrollmentInfo.put("courseId", enrollment.getCourse().getId());
                enrollmentInfo.put("courseTitle", enrollment.getCourse().getTitle());
                enrollmentInfo.put("status", enrollment.getStatus().toString());
                enrollmentInfo.put("enrolledAt", enrollment.getEnrolledAt());
                result.add(enrollmentInfo);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getStudentsByBatchId(Long batchId) {
        List<Map<String, Object>> result = new ArrayList<>();
        Set<Long> uniqueStudents = new HashSet<>();
        
        try {
            List<Enrollment> enrollments = enrollmentRepository.findByBatchIdWithStudent(batchId);
            
            for (Enrollment enrollment : enrollments) {
                Long studentId = enrollment.getStudent().getId();
                if (!uniqueStudents.contains(studentId)) {
                    uniqueStudents.add(studentId);
                    
                    Map<String, Object> studentInfo = new HashMap<>();
                    studentInfo.put("studentId", studentId);
                    studentInfo.put("studentName", enrollment.getStudent().getName());
                    studentInfo.put("studentEmail", enrollment.getStudent().getEmail());
                    studentInfo.put("enrolledAt", enrollment.getEnrolledAt());
                    studentInfo.put("status", enrollment.getStatus().toString());
                    
                    List<Map<String, Object>> courses = new ArrayList<>();
                    for (Enrollment e : enrollments) {
                        if (e.getStudent().getId().equals(studentId)) {
                            Map<String, Object> courseInfo = new HashMap<>();
                            courseInfo.put("courseId", e.getCourse().getId());
                            courseInfo.put("courseTitle", e.getCourse().getTitle());
                            courseInfo.put("status", e.getStatus().toString());
                            courses.add(courseInfo);
                        }
                    }
                    studentInfo.put("courses", courses);
                    studentInfo.put("totalCourses", courses.size());
                    
                    result.add(studentInfo);
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return result;
    }


}