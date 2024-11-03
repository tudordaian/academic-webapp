package com.example.moodle.entities;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.enums.DisciplineCategory;
import com.example.moodle.enums.DisciplineType;
import com.example.moodle.enums.ExamType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "discipline")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Discipline {
    @Id
    @Column(name = "code")
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Professor disciplineOwner;

    @Column(name = "discipline_name", nullable = false)
    private String disciplineName;

    @Column(name = "study_year", nullable = false)
    private int studyYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "discipline_type", nullable = false)
    private DisciplineType disciplineType;

    @Enumerated(EnumType.STRING)
    @Column(name = "discipine_category", nullable = false)
    private DisciplineCategory disciplineCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "exam_type", nullable = false)
    private ExamType examType;

    @ManyToMany(mappedBy = "disciplines")
    private Set<Student> students = new HashSet<>();
//    @OneToMany(mappedBy = "discipline")
//    private List<StudentDiscipline> studentDisciplines;

    public Discipline(DisciplineDTO disciplineDTO, Professor disciplineOwner) {
        this.code = disciplineDTO.getCode();
        this.disciplineOwner = disciplineOwner;
        this.disciplineName = disciplineDTO.getDisciplineName();
        this.studyYear = disciplineDTO.getStudyYear();
        this.disciplineType = DisciplineType.valueOf(disciplineDTO.getDisciplineType());
        this.disciplineCategory = DisciplineCategory.valueOf(disciplineDTO.getDisciplineCategory());
        this.examType = ExamType.valueOf(disciplineDTO.getExamType());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Discipline that = (Discipline) o;
        return code.equals(that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
