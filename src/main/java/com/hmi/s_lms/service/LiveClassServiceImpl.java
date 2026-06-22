package com.hmi.s_lms.service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.LiveClass;
import com.hmi.s_lms.repository.LiveClassRepository;

@Service
public class LiveClassServiceImpl implements LiveClassService {
	
	private final LiveClassRepository liveClassRepository;
	private final GoogleCalendarService googleCalendarService;

	public LiveClassServiceImpl(LiveClassRepository liveClassRepository, GoogleCalendarService googleCalendarService) {
		this.liveClassRepository = liveClassRepository;
		this.googleCalendarService = googleCalendarService;
	}
	
	@Override
	public LiveClass createWithGoogleMeet(LiveClass liveClass, String accessToken) {
		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss+06:30");
			String formattedStart = liveClass.getStartTime().format(formatter);
			String formattedEnd = liveClass.getEndTime().format(formatter);

			String title = (liveClass.getPost() != null && liveClass.getPost().getContent() != null) 
					? liveClass.getPost().getContent() : "S-LMS Live Class";

			String meetLink = googleCalendarService.createGoogleMeetLink(accessToken, title, formattedStart, formattedEnd);
			
			liveClass.setMeetingLink(meetLink);
			
		} catch (Exception e) {
			throw new RuntimeException("Google Meet Link create failed! " + e.getMessage());
		}

		return liveClassRepository.save(liveClass);
	}

	@Override
	public LiveClass create(LiveClass liveClass) {
		// TODO Auto-generated method stub
		return liveClassRepository.save(liveClass);
	}

	@Override
	public List<LiveClass> getAll() {
		// TODO Auto-generated method stub
		return liveClassRepository.findAll();
	}

	@Override
	public Optional<LiveClass> getById(Long id) {
		// TODO Auto-generated method stub
		return liveClassRepository.findById(id);
	}

	@Override
	public LiveClass update(LiveClass liveClass, Long id, String accessToken) {

		LiveClass old = liveClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Live class not found"));

		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss+06:30");
			String formattedStart = liveClass.getStartTime().format(formatter);
			String formattedEnd = liveClass.getEndTime().format(formatter);

			String title = (liveClass.getPost() != null && liveClass.getPost().getContent() != null) 
					? liveClass.getPost().getContent() : "S-LMS Live Class (Updated)";

			String newMeetLink = googleCalendarService.createGoogleMeetLink(accessToken, title, formattedStart, formattedEnd);
			
			old.setMeetingLink(newMeetLink);
			
		} catch (Exception e) {
			throw new RuntimeException("Google Meet update fail! " + e.getMessage());
		}

        old.setStartTime(liveClass.getStartTime());
        old.setEndTime(liveClass.getEndTime());
        old.setPost(liveClass.getPost());

        return liveClassRepository.save(old);
	}

	@Override
	public void delete(Long id) {
		// TODO Auto-generated method stub
		liveClassRepository.deleteById(id);
	}

}
