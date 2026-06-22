package com.hmi.s_lms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hmi.s_lms.entity.Batch;

public interface BatchRepository extends JpaRepository<Batch, Long> {
	
    Optional<Batch> findByJoinCode(String joinCode);

    List<Batch> findByOrganizationId(Long id);
	
    boolean existsByJoinCode(String joinCode);

}
