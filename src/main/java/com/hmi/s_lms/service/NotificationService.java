package com.hmi.s_lms.service;

import java.util.List;

import com.hmi.s_lms.entity.Notification;

public interface NotificationService {
	
	Notification create(Notification notification);

    List<Notification> getByUser(Long userId);

    Notification markAsRead(Long id);
    
    void delete(Long id);

}
