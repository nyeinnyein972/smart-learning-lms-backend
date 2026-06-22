package com.hmi.s_lms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hmi.s_lms.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
	
	List<Notification> findByUserId(Long userId);

}
