package com.hmi.s_lms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hmi.s_lms.entity.Option;

public interface OptionRepository extends JpaRepository<Option, Long> {
	
	List<Option> findByQuestionId(Long questionId);

}
