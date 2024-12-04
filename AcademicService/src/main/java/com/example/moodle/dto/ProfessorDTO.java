package com.example.moodle.dto;

import com.example.moodle.entities.Professor;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfessorDTO {
    @Id
    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
    private String teachingQualification;
    private String associationType;
    private String affiliation;

    public ProfessorDTO(Professor professor) {
        this.id = professor.getId();
        this.firstName = professor.getFirstName();
        this.lastName = professor.getLastName();
        this.email = professor.getEmail();
        this.teachingQualification = String.valueOf(professor.getTeachingQualification());
        this.associationType = String.valueOf(professor.getAssociationType());
        this.affiliation = professor.getAffiliation();
    }
}
