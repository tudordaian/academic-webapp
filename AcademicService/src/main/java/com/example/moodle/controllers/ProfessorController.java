package com.example.moodle.controllers;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.ProfessorDTO;
import com.example.moodle.exceptions.DuplicateEmailException;
import com.example.moodle.exceptions.InvalidAssociationException;
import com.example.moodle.exceptions.InvalidTeachingQualificationException;
import com.example.moodle.services.ProfessorService;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/academicdb/professors")
public class ProfessorController {
    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<ProfessorDTO>> getProfessorById(@PathVariable Long id) {
        return professorService.getProfessorById(id)
                .map(this::toEntityModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/{id}/disciplines")
    public ResponseEntity<List<DisciplineDTO>> getDisciplinesByProfessorId(@PathVariable Long id) {
        return professorService.getDisciplinesByProfessorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping
    public ResponseEntity<?> getAllProfessors(
            @RequestParam(required = false) String qualification,
            @RequestParam(required = false) String first_name) {
        List<ProfessorDTO> professors;
        if (qualification != null) {
            try {
                professors = professorService.getProfessorsByQualification(qualification);
            } catch (InvalidTeachingQualificationException e) {
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
            }
        } else if (first_name != null) {
            professors = professorService.getProfessorsByName(first_name);
        } else {
            professors = professorService.getAllProfessors();
        }
        if (professors.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        List<EntityModel<ProfessorDTO>> resources = professors.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(resources);
    }

    @PostMapping()
    public ResponseEntity<?> createProfessor(@RequestBody ProfessorDTO professorDTO) {
        try {
            ProfessorDTO createdProfessor = professorService.createProfessor(professorDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProfessor);
        } catch (DuplicateEmailException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (InvalidAssociationException | InvalidTeachingQualificationException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProfessor(
            @PathVariable Long id,
            @RequestBody ProfessorDTO professorDTO) {
        try {
            return professorService.updateProfessor(id, professorDTO)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (DuplicateEmailException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (InvalidAssociationException | InvalidTeachingQualificationException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfessor(@PathVariable Long id) {
        if (professorService.deleteProfessor(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    private EntityModel<ProfessorDTO> toEntityModel(ProfessorDTO professorDTO) {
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
}
