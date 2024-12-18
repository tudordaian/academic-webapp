package com.example.moodle.controllers;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.exceptions.*;
import com.example.moodle.services.DisciplineService;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/academicdb/disciplines")
public class DisciplineController {
    private final DisciplineService disciplineService;
    private final RestTemplate restTemplate;

    public DisciplineController(DisciplineService discpiplineService, RestTemplate restTemplate) {
        this.disciplineService = discpiplineService;
        this.restTemplate = restTemplate;
    }

    @GetMapping
    public ResponseEntity<?> getAllDisciplines(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category) {
        Optional<List<DisciplineDTO>> disciplinePage;
        if (type != null && category != null) {
            try {
                disciplinePage = disciplineService.getDisciplinesByTypeAndCategory(type, category);
            } catch (InvalidDisciplineTypeException | InvalidDisciplineCategoryException e) {
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
            }
        } else {
            disciplinePage = disciplineService.getAllDisciplines(page, size);
        }
        Optional<Object> resources = Optional.ofNullable(disciplinePage.get()
                .stream()
                .map(this::toEntityModel));
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{code}")
    public ResponseEntity<DisciplineDTO> getDisciplineByCode(@PathVariable String code) {
        return disciplineService.getDisciplineByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PutMapping("/{code}")
    public ResponseEntity<?> createOrUpdateDiscipline(
            @PathVariable String code,
            @RequestBody DisciplineDTO disciplineDTO) {
        disciplineDTO.setCode(code);
        try {
            if (disciplineService.getDisciplineByCode(code).isPresent()) {
                DisciplineDTO updatedDiscipline = disciplineService.createOrUpdateDiscipline(code, disciplineDTO);
                return ResponseEntity.ok(updatedDiscipline);
            } else {
                DisciplineDTO createdDiscipline = disciplineService.createOrUpdateDiscipline(code, disciplineDTO);
                return ResponseEntity.status(HttpStatus.CREATED).body(createdDiscipline);
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (InvalidProfessorIdException |
                 InvalidDisciplineTypeException |
                 InvalidDisciplineCategoryException |
                 InvalidExamTypeException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteDiscipline(@PathVariable String code) {
        // Verific intai daca exista si continutul disciplinei in Mongo ca sa il sterg
        String mongoUrl = "http://localhost:8081/api/mongodb/disciplines?code=" + code;
        try {
            ResponseEntity<DisciplineDTO> mongoResponse = restTemplate.getForEntity(mongoUrl, DisciplineDTO.class);
            if (mongoResponse.getStatusCode() == HttpStatus.OK) {
                restTemplate.delete(mongoUrl);
            }
        } catch (HttpClientErrorException.NotFound ignored) {}

        if (disciplineService.deleteDiscipline(code)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    private EntityModel<DisciplineDTO> toEntityModel(DisciplineDTO disciplineDTO) {
        // Mongo link
        String mongoUrl = "http://localhost:8081/api/mongodb/disciplines/" + disciplineDTO.getCode();
        Link mongoLink = Link.of(mongoUrl).withRel("mongo");
        // Self link
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .getDisciplineByCode(disciplineDTO.getCode())).withSelfRel();
        // Parent link
        Link parentLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                        .getAllDisciplines(0, 10, null, null)).withRel("parent")
                        .expand();
        return EntityModel.of(disciplineDTO, mongoLink, selfLink, parentLink);
    }
}