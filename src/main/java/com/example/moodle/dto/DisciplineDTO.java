package com.example.moodle.dto;

import com.example.moodle.entities.Discipline;
import com.example.moodle.enums.DisciplineCategory;
import com.example.moodle.enums.DisciplineType;
import com.example.moodle.enums.ExamType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DisciplineDTO {
    @Id
    private String code;
    private int disciplineOwnerId;
    private String disciplineName;
    private int studyYear;
    private String disciplineType;
    private String disciplineCategory;
    private String examType;

    public DisciplineDTO(Discipline discipline) {
        this.code = discipline.getCode();
        this.disciplineOwnerId = discipline.getDisciplineOwner().getId();
        this.disciplineName = discipline.getDisciplineName();
        this.studyYear = discipline.getStudyYear();
        this.disciplineType = String.valueOf(discipline.getDisciplineType());
        this.disciplineCategory = String.valueOf(discipline.getDisciplineCategory());
        this.examType = String.valueOf(discipline.getExamType());
    }
}
