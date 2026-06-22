package com.hmi.s_lms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "answers")
public class Answer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private User student;

    @ManyToOne
    @JoinColumn(name = "selected_option_id")
    private Option selectedOption;
    
    @ManyToOne
    @JoinColumn(name = "quiz_attempt_id")
    @JsonIgnoreProperties({"student", "quiz"})
    private QuizAttempt quizAttempt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public Option getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(Option selectedOption) {
        this.selectedOption = selectedOption;
    }

    public QuizAttempt getQuizAttempt() {
        return quizAttempt;
    }

    public void setQuizAttempt(QuizAttempt quizAttempt) {
        this.quizAttempt = quizAttempt;
    }

    public Answer(Long id, Question question, User student, Option selectedOption, QuizAttempt quizAttempt) {
        super();
        this.id = id;
        this.question = question;
        this.student = student;
        this.selectedOption = selectedOption;
        this.quizAttempt = quizAttempt;
    }

    public Answer(Question question, User student, Option selectedOption, QuizAttempt quizAttempt) {
        super();
        this.question = question;
        this.student = student;
        this.selectedOption = selectedOption;
        this.quizAttempt = quizAttempt;
    }

    public Answer() {
    }
}