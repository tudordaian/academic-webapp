package com.example.moodle.dto;

import com.example.moodle.entities.Student;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentDTO {
    @Id
    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
    private String academicDegree;
    private Integer studyYear;
    private Integer group;

    public StudentDTO(Student student) {
        this.id = student.getId();
        this.firstName = student.getFirstName();
        this.lastName = student.getLastName();
        this.email = student.getEmail();
        this.academicDegree = String.valueOf(student.getAcademicDegree());
        this.studyYear = student.getStudyYear();
        this.group = student.getGroup();
    }
}
