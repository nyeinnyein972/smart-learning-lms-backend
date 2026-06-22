package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.hmi.s_lms.entity.Material;

public interface MaterialService {
	
	Material uploadMaterial(Long lessonId, MultipartFile file);

    List<Material> getAllMaterials();

    Optional<Material> getById(Long id);

    List<Material> getByLesson(Long lessonId);

    void deleteMaterial(Long id);

}
