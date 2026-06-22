package com.hmi.s_lms.entity;

import java.util.List;

public class CourseContentDTO {
	
    private Section section;
    private List<LessonWithMaterials> lessons;

    public Section getSection() {
    	return section; 
    	}
    public void setSection(Section section) { 
    	this.section = section;
    	}
    public List<LessonWithMaterials> getLessons() {
    	return lessons;
    	}
    public void setLessons(List<LessonWithMaterials> lessons) {
    	this.lessons = lessons;
    	}

    public static class LessonWithMaterials {
        private Lesson lesson;
        private List<Material> materials;

        public Lesson getLesson() {
        	return lesson; 
        	}
        public void setLesson(Lesson lesson) { 
        	this.lesson = lesson;
        	}
        public List<Material> getMaterials() {
        	return materials; 
        	}
        public void setMaterials(List<Material> materials) { 
        	this.materials = materials;
        	}
    }
    
}
