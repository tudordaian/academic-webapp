package com.example.moodle.controllers;


import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.StudentDTO;
import com.example.moodle.exceptions.*;
import com.example.moodle.grpc.JwtInterceptor;
import com.example.moodle.services.StudentService;
import com.example.moodle.utils.HateoasUtil;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/academicdb/students")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private static final Logger logger = LoggerFactory.getLogger(JwtInterceptor.class);

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<StudentDTO> students = studentService.getAllStudents(page, size);
        if(students.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        List<EntityModel<StudentDTO>> resources = students.stream()
                .map(HateoasUtil::toStudentEntityModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/user")
    public ResponseEntity<EntityModel<StudentDTO>> getStudentByUsername(@RequestParam String username) {
        return studentService.getStudentByUsername(username)
                .map(HateoasUtil::toStudentEntityModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<StudentDTO>> getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id)
                .map(HateoasUtil::toStudentEntityModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/{id}/disciplines")
    public ResponseEntity<List<EntityModel<DisciplineDTO>>> getDisciplnesByStudentId(@PathVariable Long id) {
        Optional<List<DisciplineDTO>> disciplines = studentService.getDisciplinesByStudentId(id);
        if (disciplines.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        List<EntityModel<DisciplineDTO>> resources = disciplines.get().stream()
                .map(HateoasUtil::toMongoDisciplineEntityModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(resources);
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

    @GetMapping("/isEnrolled")
    public ResponseEntity<Boolean> isStudentEnrolledInCourse(@RequestParam String email, @RequestParam String courseCode) {
        Long studentId = studentService.findIdByEmail(email);
        boolean isEnrolled = studentService.isStudentEnrolledInCourse(studentId, courseCode);
        logger.info("Student with email {} is enrolled in course {}: {}", email, courseCode, isEnrolled);
        return ResponseEntity.ok(isEnrolled);
    }

}
