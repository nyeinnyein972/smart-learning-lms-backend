package com.hmi.s_lms.service;

import java.io.File;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hmi.s_lms.entity.Lesson;
import com.hmi.s_lms.entity.Material;
import com.hmi.s_lms.repository.LessonRepository;
import com.hmi.s_lms.repository.MaterialRepository;

@Service
public class MaterialServiceImpl implements MaterialService {
	
	private final MaterialRepository materialRepository;
    private final LessonRepository lessonRepository;

    public MaterialServiceImpl(MaterialRepository materialRepository,
                               LessonRepository lessonRepository) {
        this.materialRepository = materialRepository;
        this.lessonRepository = lessonRepository;
    }

	@Override
	public Material uploadMaterial(Long lessonId, MultipartFile file) {

		Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + lessonId));

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Uploaded file is empty");
        }

        try {
            String originalFileName = file.getOriginalFilename();
            String fileName = System.currentTimeMillis() + "_" + originalFileName;

            String projectPath = System.getProperty("user.dir");
            String uploadDir = projectPath + File.separator + "src" + File.separator + "main" + 
                               File.separator + "resources" + File.separator + "static" + File.separator + "uploads";

            File folder = new File(uploadDir);
            if (!folder.exists()) {
                folder.mkdirs();
            }

            Path targetPath = Paths.get(uploadDir).resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            Material material = new Material();
            material.setFileName(originalFileName);
            material.setFileUrl("/uploads/" + fileName);
            material.setLesson(lesson);

            return materialRepository.save(material);

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("File upload failed due to I/O error: " + e.getMessage());
        }
    }

	@Override
	public List<Material> getAllMaterials() {
		// TODO Auto-generated method stub
		return materialRepository.findAll();
	}

	@Override
	public Optional<Material> getById(Long id) {
		// TODO Auto-generated method stub
		return materialRepository.findById(id);
	}

	@Override
	public List<Material> getByLesson(Long lessonId) {
		// TODO Auto-generated method stub
		return materialRepository.findByLessonId(lessonId);
	}

	@Override
	public void deleteMaterial(Long id) {
		// TODO Auto-generated method stub
		materialRepository.deleteById(id);
	}

}
