package com.hmi.s_lms.service;

import java.util.List;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Notification;
import com.hmi.s_lms.repository.NotificationRepository;

@Service
public class NotificationServiceImpl implements NotificationService {

	private final NotificationRepository notificationRepository;
	private final SimpMessagingTemplate messagingTemplate;
	
	public NotificationServiceImpl(NotificationRepository notificationRepository, SimpMessagingTemplate messagingTemplate) {
		super();
		this.notificationRepository = notificationRepository;
		this.messagingTemplate = messagingTemplate;
	}

	@Override
	public Notification create(Notification notification) {

		Notification savedNotification = notificationRepository.save(notification);
	    
	    if (savedNotification.getUser() != null) {

	    	String principalName = String.valueOf(savedNotification.getUser().getId()); 
	        
	        if (principalName != null && !principalName.trim().isEmpty()) {
	            messagingTemplate.convertAndSendToUser(
	                principalName,
	                "/topic/notifications",
	                savedNotification
	            );
	            System.out.println("🚀 WebSocket Notification pushed to Principal User: " + principalName);
	        }
	    }
	    
	    return savedNotification;
	}

	@Override
	public List<Notification> getByUser(Long userId) {
		// TODO Auto-generated method stub
		return notificationRepository.findByUserId(userId);
	}

	@Override
	public Notification markAsRead(Long id) {
		// TODO Auto-generated method stub
		Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        n.setIsRead(true);
        return notificationRepository.save(n);
	}

	@Override
	public void delete(Long id) {
		// TODO Auto-generated method stub
		Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
		notificationRepository.delete(n);
	}

}
