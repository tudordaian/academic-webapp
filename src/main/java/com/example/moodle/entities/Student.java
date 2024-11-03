package com.example.moodle.entities;

import com.example.moodle.dto.StudentDTO;
import com.example.moodle.enums.AcademicDegree;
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
@Table(name = "student")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "email", unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "academic_degree", nullable = false)
    private AcademicDegree academicDegree;

    @Column(name = "study_year", nullable = false)
    private int studyYear;

    @Column(name = "study_group", nullable = false)
    private int group;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "student_discipline",
        joinColumns = @JoinColumn(name = "student_id"),
        inverseJoinColumns = @JoinColumn(name = "code"))
    private Set<Discipline> disciplines = new HashSet<>();

//    @OneToMany(mappedBy = "student")
//    private List<StudentDiscipline> studentDisciplines;

    public Student(StudentDTO studentDTO) {
        this.id = studentDTO.getId();
        this.firstName = studentDTO.getFirstName();
        this.lastName = studentDTO.getLastName();
        this.email = studentDTO.getEmail();
        this.academicDegree = AcademicDegree.valueOf(studentDTO.getAcademicDegree());
        this.studyYear = studentDTO.getStudyYear();
        this.group = studentDTO.getGroup();
    }

    public void addDiscipline(Discipline discipline) {
        disciplines.add(discipline);
        discipline.getStudents().add(this);
    }

    public void removeDiscipline(Discipline discipline) {
        disciplines.remove(discipline);
        discipline.getStudents().remove(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student that = (Student) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
