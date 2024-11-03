package com.example.moodle.controllers;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.ProfessorDTO;
import com.example.moodle.services.DisciplineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/academicdb/disciplines")
public class DisciplineController {
    @Autowired
    private DisciplineService disciplineService;

    @GetMapping
    public ResponseEntity<Optional<Object>> getAllDisciplines(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Optional<List<DisciplineDTO>> disciplinePage = disciplineService.getAllDisciplines(page, size);
        Optional<Object> resources = Optional.ofNullable(disciplinePage.get()
                .stream()
                .map(disciplineDTO -> toEntityModel(disciplineDTO)));
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{code}")
    public ResponseEntity<DisciplineDTO> getDisciplineByCode(@PathVariable String code) {
        return disciplineService.getDisciplineByCode(code)
                .map(disciplineDTO -> ResponseEntity.ok(disciplineDTO))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/{code}")
    public ResponseEntity<DisciplineDTO> createDiscipline(@PathVariable String code, @RequestBody DisciplineDTO disciplineDTO){
        disciplineDTO.setCode(code);
        if(disciplineService.getDisciplineByCode(code).isPresent()) {
            DisciplineDTO updatedDiscipline = disciplineService.createDiscipline(code, disciplineDTO);
            return ResponseEntity.ok(updatedDiscipline);
        } else {
            DisciplineDTO createdDiscipline = disciplineService.createDiscipline(code, disciplineDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdDiscipline);
        }
    }

    @PutMapping("/{code}")
    public ResponseEntity<DisciplineDTO> updateDiscipline(@PathVariable String code, @RequestBody DisciplineDTO disciplineDTO) {
        return disciplineService.updateDiscipline(code, disciplineDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteDiscipline(@PathVariable String code) {
        if (disciplineService.deleteDiscipline(code)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    private EntityModel<DisciplineDTO> toEntityModel(DisciplineDTO disciplineDTO) {
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .getDisciplineByCode(disciplineDTO.getCode())).withSelfRel();
        Link parentLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .getAllDisciplines(0, 10)).withRel("parent");
        return EntityModel.of(disciplineDTO, selfLink, parentLink);
    }
}
