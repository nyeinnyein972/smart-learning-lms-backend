package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Section;

public interface SectionService {
	
	Section createSection(Section section);

    List<Section> getAllSections();

    Optional<Section> getById(Long id);

    List<Section> getByCourse(Long courseId);

    Section updateSection(Section section, Long id);

    void deleteSection(Long id);

}
