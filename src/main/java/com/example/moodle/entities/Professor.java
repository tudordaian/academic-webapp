package com.example.moodle.entities;

import com.example.moodle.dto.ProfessorDTO;
import com.example.moodle.enums.AssociationType;
import com.example.moodle.enums.TeachingQualification;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "professor")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Professor {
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
    @Column(name = "teaching_qualification")
    private TeachingQualification teachingQualification;

    @Enumerated(EnumType.STRING)
    @Column(name = "association_type", nullable = false)
    private AssociationType associationType;

    @Column(name = "affiliation")
    private String affiliation;

    @OneToMany(mappedBy = "disciplineOwner",
               cascade = CascadeType.ALL,
               orphanRemoval = true)
    private List<Discipline> disciplines;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Professor that = (Professor) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // TODO vezi daca add si remove o sa modifice persistenta automat la apelul lor
    public void addDiscipline(Discipline discipline) {
        disciplines.add(discipline);
        discipline.setDisciplineOwner(this);
    }

    public void removeDiscipline(Discipline discipline) {
        disciplines.remove(discipline);
        discipline.setDisciplineOwner(null);
    }

    public Professor(ProfessorDTO professorDTO) {
        this.id = professorDTO.getId();
        this.firstName = professorDTO.getFirstName();
        this.lastName = professorDTO.getLastName();
        this.email = professorDTO.getEmail();
        this.teachingQualification = TeachingQualification.valueOf(professorDTO.getTeachingQualification());
        this.associationType = AssociationType.valueOf(professorDTO.getAssociationType());
        this.affiliation = professorDTO.getAffiliation();
    }
}
