package com.hmi.s_lms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hmi.s_lms.entity.Enrollment;
import com.hmi.s_lms.entity.EnrollmentStatus;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
	
	List<Enrollment> findByCourseId(Long courseId);
	
	List<Enrollment> findByStudentId(Long studentId);
	
    List<Enrollment> findByStudentIdAndStatus(Long studentId, EnrollmentStatus status);

    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);
    
    List<Enrollment> findByCourseIdAndStatus(Long courseId, EnrollmentStatus status);
    
    List<Enrollment> findByBatchId(Long batchId);
    
    List<Enrollment> findByBatchIdAndStatus(Long batchId, EnrollmentStatus status);
    
    List<Enrollment> findByStudentIdAndBatchId(Long studentId, Long batchId);
    
    long countByCourseIdInAndStatus(List<Long> courseIds, EnrollmentStatus status);

    @Query("SELECT e FROM Enrollment e WHERE e.course.id IN :courseIds AND e.status = com.hmi.s_lms.entity.EnrollmentStatus.Pending ORDER BY e.enrolledAt DESC")
    List<Enrollment> findPendingEnrollmentsByCourseIds(@Param("courseIds") List<Long> courseIds);
    
    @Query("SELECT COUNT(e) > 0 FROM Enrollment e WHERE e.student.id = :studentId AND e.batch.id = :batchId")
    boolean existsByStudentIdAndBatchId(@Param("studentId") Long studentId, @Param("batchId") Long batchId);
    
    @Query("SELECT e FROM Enrollment e JOIN FETCH e.student WHERE e.batch.id = :batchId")
    List<Enrollment> findByBatchIdWithStudent(@Param("batchId") Long batchId);
    
    @Query("SELECT e FROM Enrollment e WHERE e.batch.id = :batchId AND e.course.id = :courseId")
    List<Enrollment> findByBatchIdAndCourseId(@Param("batchId") Long batchId, @Param("courseId") Long courseId);

    @Query("SELECT e.batch.id, COUNT(e) FROM Enrollment e WHERE e.batch.id IN :batchIds GROUP BY e.batch.id")
    List<Object[]> countEnrollmentsByBatchIds(@Param("batchIds") List<Long> batchIds);
    
    @Query("SELECT e FROM Enrollment e LEFT JOIN FETCH e.batch WHERE e.student.id = :studentId")
    List<Enrollment> findByStudentIdWithBatch(@Param("studentId") Long studentId);
    
    @Query("SELECT e FROM Enrollment e WHERE e.course.id IN :courseIds AND e.status = :status")
    List<Enrollment> findEnrollmentsByCourseIdsAndStatus(
            @Param("courseIds") List<Long> courseIds, 
            @Param("status") EnrollmentStatus status);
    
    List<Enrollment> findByCourseIdInAndStatus(List<Long> courseIds, EnrollmentStatus status);
        
    List<Enrollment> findPendingEnrollmentsByCourseIdIn(@Param("courseIds") List<Long> courseIds);

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :courseId AND e.status = :status")
    long countByCourseIdAndStatus(@Param("courseId") Long courseId, @Param("status") EnrollmentStatus status);
    
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.status = :status")
    List<Enrollment> findByStudentIdAndStatusWithBatch(@Param("studentId") Long studentId, @Param("status") EnrollmentStatus status);
    
}
