package com.example.moodle.controllers;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.StudentDTO;
import com.example.moodle.exceptions.*;
import com.example.moodle.services.DisciplineService;
import com.example.moodle.utils.HateoasUtil;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/academicdb/disciplines")
@SecurityRequirement(name = "bearerAuth")
//@CrossOrigin(origins="http://localhost:3001")
public class DisciplineController {
    private final DisciplineService disciplineService;
    private final RestTemplate restTemplate;

    public DisciplineController(DisciplineService discpiplineService, RestTemplate restTemplate) {
        this.disciplineService = discpiplineService;
        this.restTemplate = restTemplate;
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllDisciplines(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category) {

        List<DisciplineDTO> disciplinePage;
        try {
            disciplinePage = disciplineService.getAllDisciplines(page, size, type, category);
        } catch (InvalidDisciplineTypeException | InvalidDisciplineCategoryException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Collections.singletonMap("error", e.getMessage()));
        }
        if (disciplinePage.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Object resources = disciplinePage
                .stream()
                .map(disciplineDTO -> HateoasUtil.toDisciplineEntityModel(disciplineDTO, disciplineDTO.getDisciplineOwnerId()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(resources);
    }


    @GetMapping("/{code}")
    public ResponseEntity<EntityModel<DisciplineDTO>> getDisciplineByCode(@PathVariable String code) {
        return disciplineService.getDisciplineByCode(code)
                .map(disciplineDTO -> HateoasUtil.toDisciplineEntityModel(disciplineDTO, disciplineDTO.getDisciplineOwnerId()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/{code}/students")
    public ResponseEntity<List<StudentDTO>> getStudentsByDisciplineCode(@PathVariable String code) {
        Optional<List<StudentDTO>> students = disciplineService.getStudentsByDisciplineCode(code);
        return students.map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> createOrUpdateDiscipline(@PathVariable Long id, @RequestBody DisciplineDTO disciplineDTO, HttpServletRequest request) {
        try {
            if (disciplineService.getDisciplineByCode(disciplineDTO.getCode()).isPresent()) {
                DisciplineDTO updatedDiscipline = disciplineService.createOrUpdateDiscipline(id, disciplineDTO, request);
                return ResponseEntity.ok(updatedDiscipline);
            } else {
                DisciplineDTO createdDiscipline = disciplineService.createOrUpdateDiscipline(id, disciplineDTO, request);
                return ResponseEntity.status(HttpStatus.CREATED).body(createdDiscipline);
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (InvalidProfessorIdException |
                 InvalidDisciplineTypeException |
                 InvalidDisciplineCategoryException |
                 InvalidExamTypeException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteDiscipline(@PathVariable String code, HttpServletRequest request) {
        if (disciplineService.getDisciplineByCode(code).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        // Verific intai daca exista si continutul disciplinei in Mongo ca sa il sterg
        // Pt asta atasez tokenul jwt la requesturile catre serviciul mongo
        String getMongoUrl = "http://course-content-mongo-service:8081/api/mongodb/disciplines?code=" + code;
        String deleteMongoUrl = "http://course-content-mongo-service:8081/api/mongodb/disciplines/delete?code=" + code;
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);
            HttpEntity<String> httpEntity = new HttpEntity<>(headers);
            try {
                ResponseEntity<DisciplineDTO> mongoResponse = restTemplate.exchange(getMongoUrl, HttpMethod.GET, httpEntity, DisciplineDTO.class);
                if (mongoResponse.getStatusCode() == HttpStatus.OK) {
                    restTemplate.exchange(deleteMongoUrl, HttpMethod.DELETE, httpEntity, Void.class);
                }
            } catch (HttpClientErrorException.NotFound ignored) {}
        }

        if (disciplineService.deleteDiscipline(code)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}