package com.example.moodle.controllers;


import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.ProfessorDTO;
import com.example.moodle.dto.StudentDTO;
import com.example.moodle.exceptions.*;
import com.example.moodle.services.StudentService;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/academicdb/students")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public ResponseEntity<?> getAllStudents() {
        List<StudentDTO> students = studentService.getAllStudents();
        List<EntityModel<StudentDTO>> resources = students.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<StudentDTO>> getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id)
                .map(this::toEntityModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/{id}/disciplines")
    public ResponseEntity<List<DisciplineDTO>> getDisciplnesByStudentId(@PathVariable Long id) {
        Optional<List<DisciplineDTO>> disciplines = studentService.getDisciplinesByStudentId(id);
        return disciplines.map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<?> createStudent(@RequestBody StudentDTO studentDTO) {
        try {
            StudentDTO createdStudent = studentService.createStudent(studentDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdStudent);
        } catch (DuplicateEmailException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (InvalidGroupNumberException |
                 InvalidStudyYearException |
                 YearDoesNotMatchGroupException |
                 YearDoesNotMatchDegreeException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @RequestBody StudentDTO studentDTO) {
        try {
            return studentService.updateStudent(id, studentDTO)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (DuplicateEmailException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (InvalidGroupNumberException |
                 InvalidStudyYearException |
                 YearDoesNotMatchGroupException |
                 YearDoesNotMatchDegreeException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (studentService.deleteStudent(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    private EntityModel<StudentDTO> toEntityModel(StudentDTO studentDTO) {
        // Self link
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(StudentController.class)
                .getStudentById(Long.valueOf(studentDTO.getId()))).withSelfRel();
        // Parent link
        Link parentLink = Link.of("http://localhost:8080/api/academicdb/students").withRel("parent");
        // Student's disciplines link
        Link disciplinesLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(StudentController.class)
                .getDisciplnesByStudentId(Long.valueOf(studentDTO.getId()))).withRel("disciplines");
        return EntityModel.of(studentDTO, selfLink, parentLink, disciplinesLink);
    }
}
