package com.example.moodle.utils;

import com.example.moodle.controllers.DisciplineController;
import com.example.moodle.controllers.ProfessorController;
import com.example.moodle.controllers.StudentController;
import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.ProfessorDTO;
import com.example.moodle.dto.StudentDTO;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;

public class HateoasUtil {

    public static EntityModel<StudentDTO> toStudentEntityModel(StudentDTO studentDTO) {
        // Self link
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(StudentController.class)
                .getStudentById(Long.valueOf(studentDTO.getId()))).withSelfRel();
        // Parent link
        Link parentLink = Link.of("http://localhost:8080/api/academicdb/students?page=0&size=10").withRel("parent");
        // Student's disciplines link
        Link disciplinesLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(StudentController.class)
                .getDisciplnesByStudentId(Long.valueOf(studentDTO.getId()))).withRel("disciplines");
        return EntityModel.of(studentDTO, selfLink, parentLink, disciplinesLink);
    }

    public static EntityModel<DisciplineDTO> toDisciplineEntityModel(DisciplineDTO disciplineDTO) {
        // Mongo link
        String mongoUrl = "http://localhost:8081/api/mongodb/disciplines?code=" + disciplineDTO.getCode();
        Link mongoLink = Link.of(mongoUrl).withRel("mongo");
        // Self link
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .getDisciplineByCode(disciplineDTO.getCode())).withSelfRel();
        // Parent link
        Link parentLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                        .getAllDisciplines(0, 10, null, null)).withRel("parent")
                .expand();
        // Discipline's students link
        String disciplinesStudentsUrl = "http://localhost:8080/api/academicdb/disciplines/" + disciplineDTO.getCode() + "/students";
        Link disciplinesStudentsLink = Link.of(disciplinesStudentsUrl).withRel("discipline's students");

        return EntityModel.of(disciplineDTO, mongoLink, selfLink, parentLink, disciplinesStudentsLink);
    }

    public static EntityModel<DisciplineDTO> toMongoDisciplineEntityModel(DisciplineDTO disciplineDTO) {
        // Mongo link
        String mongoUrl = "http://localhost:8081/api/mongodb/disciplines?code=" + disciplineDTO.getCode();
        Link mongoLink = Link.of(mongoUrl).withRel("mongo");
        return EntityModel.of(disciplineDTO, mongoLink);
    }

    public static EntityModel<ProfessorDTO> toProfessorEntityModel(ProfessorDTO professorDTO) {
        // Self link
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProfessorController.class)
                .getProfessorById(Long.valueOf(professorDTO.getId()))).withSelfRel();
        // Parent link
        Link parentLink = Link.of("http://localhost:8080/api/academicdb/professors").withRel("parent");
        // Professor's disciplines link
        Link disciplinesLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProfessorController.class)
                .getDisciplinesByProfessorId(Long.valueOf(professorDTO.getId()))).withRel("disciplines");
        return EntityModel.of(professorDTO, selfLink, parentLink, disciplinesLink);
    }

    public static EntityModel<DisciplineDTO> toDisciplineEntityModelForProfessor(DisciplineDTO disciplineDTO) {
        // Self link
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProfessorController.class)
                .getDisciplinesByProfessorId((long) disciplineDTO.getDisciplineOwnerId())).withSelfRel();
        // Parent link
        Link parentLink = Link.of("http://localhost:8080/api/academicdb/professors/" + disciplineDTO.getDisciplineOwnerId()).withRel("parent");
        // Discipline's students link
        Link disciplinesStudentsLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProfessorController.class)
                .getStudentsByDisciplineCode(disciplineDTO.getCode())).withRel("students");
        return EntityModel.of(disciplineDTO, selfLink, parentLink, disciplinesStudentsLink);
    }
}