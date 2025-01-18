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
                .getStudentById(Long.valueOf(studentDTO.getId()))).withSelfRel().withType("GET");
        // Parent link
        Link parentLink = Link.of("http://localhost:8080/api/academicdb/students/all?page=0&size=10")
                .withRel("parent").withType("GET");
        // Student's disciplines link
        Link disciplinesLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(StudentController.class)
                .getDisciplnesByStudentId(Long.valueOf(studentDTO.getId()))).withRel("disciplines").withType("GET");
        // Post link
        Link postLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(StudentController.class)
                .createStudent(studentDTO)).withRel("create").withType("POST");
        // Update link
        Link updateLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(StudentController.class)
                .updateStudent(Long.valueOf(studentDTO.getId()), studentDTO)).withRel("update").withType("PUT");
        // Delete link
        Link deleteLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(StudentController.class)
                .deleteStudent(Long.valueOf(studentDTO.getId()))).withRel("delete").withType("DELETE");
        return EntityModel.of(studentDTO, selfLink, parentLink, disciplinesLink, postLink, updateLink, deleteLink);
    }

    public static EntityModel<DisciplineDTO> toDisciplineEntityModel(DisciplineDTO disciplineDTO, Long professorId) {
        // Mongo link
        String mongoUrl = "http://localhost:8081/api/mongodb/disciplines?code=" + disciplineDTO.getCode();
        Link mongoLink = Link.of(mongoUrl).withRel("mongo").withType("GET");
        // Self link
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .getDisciplineByCode(disciplineDTO.getCode())).withSelfRel().withType("GET");
        // Parent link
        Link parentLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                        .getAllDisciplines(0, 10, null, null)).withRel("parent")
                .expand().withType("GET");
        // Discipline's students link
        String disciplinesStudentsUrl = "http://localhost:8080/api/academicdb/disciplines/" + disciplineDTO.getCode() + "/students";
        Link disciplinesStudentsLink = Link.of(disciplinesStudentsUrl)
                .withRel("discipline's students").withType("GET");
        // Post link
        Link postLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .createOrUpdateDiscipline(professorId, disciplineDTO, null)).withRel("create").withType("POST");
        // Update link
        Link updateLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .createOrUpdateDiscipline(professorId, disciplineDTO, null)).withRel("update").withType("PUT");
        // Delete link
        Link deleteLink = Link.of("http://localhost:8080/api/academicdb/disciplines/" + disciplineDTO.getCode())
                .withRel("delete").withType("DELETE");

        return EntityModel.of(disciplineDTO, mongoLink, selfLink, parentLink, disciplinesStudentsLink, postLink, updateLink, deleteLink);
    }

    public static EntityModel<DisciplineDTO> toMongoDisciplineEntityModel(DisciplineDTO disciplineDTO) {
        // Mongo link
        String mongoUrl = "http://localhost:8081/api/mongodb/disciplines?code=" + disciplineDTO.getCode();
        Link mongoLink = Link.of(mongoUrl).withRel("mongo").withType("GET");
        return EntityModel.of(disciplineDTO, mongoLink);
    }

    public static EntityModel<ProfessorDTO> toProfessorEntityModel(ProfessorDTO professorDTO) {
        // Self link
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProfessorController.class)
                .getProfessorById(Long.valueOf(professorDTO.getId()))).withSelfRel().withType("GET");
        // Parent link
        Link parentLink = Link.of("http://localhost:8080/api/academicdb/professors/all?page=0&size=10")
                .withRel("parent").withType("GET");
        // Professor's disciplines link
        Link disciplinesLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProfessorController.class)
                .getDisciplinesByProfessorId(Long.valueOf(professorDTO.getId())))
                .withRel("disciplines").withType("GET");
        Link allDisciplinesLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .getAllDisciplines(0, 10, null, null))
                .withRel("all disciplines").withType("GET");
        // Post link
        Link postLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProfessorController.class)
                .createProfessor(professorDTO)).withRel("create").withType("POST");
        // Update link
        Link updateLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProfessorController.class)
                .updateProfessor(Long.valueOf(professorDTO.getId()), professorDTO))
                .withRel("update").withType("PUT");
        // Delete link
        Link deleteLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProfessorController.class)
                .deleteProfessor(Long.valueOf(professorDTO.getId())))
                .withRel("delete").withType("DELETE");
        // Upsert discipline link
        Link upsertDisciplineLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .createOrUpdateDiscipline(Long.valueOf(professorDTO.getId()), null, null))
                .withRel("upsert_discipline").withType("PUT");
        return EntityModel.of(professorDTO, selfLink, parentLink, disciplinesLink, allDisciplinesLink, postLink, updateLink, deleteLink, upsertDisciplineLink);
    }

    public static EntityModel<DisciplineDTO> toDisciplineEntityModelForProfessor(DisciplineDTO disciplineDTO) {
        // Mongo link
        String mongoUrl = "http://localhost:8081/api/mongodb/disciplines?code=" + disciplineDTO.getCode();
        Link mongoLink = Link.of(mongoUrl).withRel("mongo").withType("GET");
        // Self link
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(ProfessorController.class)
                .getDisciplinesByProfessorId((long) disciplineDTO.getDisciplineOwnerId()))
                .withSelfRel().withType("GET");
        // Parent link
        Link parentLink = Link.of("http://localhost:8080/api/academicdb/professors/" + disciplineDTO.getDisciplineOwnerId())
                .withRel("parent").withType("GET");
        // Discipline's students link
        Link disciplinesStudentsLink = Link.of("http://localhost:8080/api/academicdb/professors/"
                + disciplineDTO.getDisciplineOwnerId() + "/disciplines/"
                + disciplineDTO.getCode() + "/students").withRel("students").withType("GET");
        // Update link
        Link updateLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .createOrUpdateDiscipline(disciplineDTO.getDisciplineOwnerId(), disciplineDTO, null))
                .withRel("update").withType("PUT");
        // Delete link
        Link deleteLink = Link.of("http://localhost:8080/api/academicdb/disciplines/" + disciplineDTO.getCode())
                .withRel("delete").withType("DELETE");
        return EntityModel.of(disciplineDTO, mongoLink, selfLink, parentLink, disciplinesStudentsLink, updateLink, deleteLink);
    }
}