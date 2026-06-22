package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Section;
import com.hmi.s_lms.repository.SectionRepository;

@Service
public class SectionServiceImpl implements SectionService {
	
	private final SectionRepository sectionRepository;

    public SectionServiceImpl(SectionRepository sectionRepository) {
        this.sectionRepository = sectionRepository;
    }

	@Override
	public Section createSection(Section section) {
		// TODO Auto-generated method stub
		return sectionRepository.save(section);
	}

	@Override
	public List<Section> getAllSections() {
		// TODO Auto-generated method stub
		return sectionRepository.findAll();
	}

	@Override
	public Optional<Section> getById(Long id) {
		// TODO Auto-generated method stub
		return sectionRepository.findById(id);
	}

	@Override
	public List<Section> getByCourse(Long courseId) {
		// TODO Auto-generated method stub
		return sectionRepository.findByCourseId(courseId);
	}

	@Override
	public Section updateSection(Section section, Long id) {
		// TODO Auto-generated method stub
		Section old = sectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Section not found"));

        old.setTitle(section.getTitle());
        old.setPosition(section.getPosition());
        old.setCourse(section.getCourse());

        return sectionRepository.save(old);
	}

	@Override
	public void deleteSection(Long id) {
		// TODO Auto-generated method stub
		sectionRepository.deleteById(id);
	}

}
