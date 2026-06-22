package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.LiveClass;

public interface LiveClassService {
	
	LiveClass createWithGoogleMeet(LiveClass liveClass, String accessToken);
	
	LiveClass create(LiveClass liveClass);

    List<LiveClass> getAll();

    Optional<LiveClass> getById(Long id);

    LiveClass update(LiveClass liveClass, Long id, String accessToken);

    void delete(Long id);

}
