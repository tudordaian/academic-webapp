package com.example.coursecontentservice.controllers;

import com.example.coursecontentservice.dto.DisciplineDTO;
import org.springframework.core.io.Resource;
import com.example.coursecontentservice.services.DisciplineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/mongodb/disciplines")
public class DisciplineController {
    private final DisciplineService disciplineService;
    private final RestTemplate restTemplate;    // Pentru a face request-uri catre celalalt serviciu REST

    public DisciplineController(DisciplineService disciplineService, RestTemplate restTemplate) {
        this.disciplineService = disciplineService;
        this.restTemplate = restTemplate;
    }

    @GetMapping
    public ResponseEntity<DisciplineDTO> getDisciplineByCode(@RequestParam String code) {
        DisciplineDTO disciplineDTO = disciplineService.findByCode(code);
        if(disciplineDTO != null) {
            return ResponseEntity.ok(disciplineDTO);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/file")
    public ResponseEntity<Resource> getFile(@RequestParam String filename) {
        Resource resource = disciplineService.getFile(filename);
        if (resource != null) {
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping()
    public ResponseEntity<DisciplineDTO> createDiscipline(@RequestBody DisciplineDTO disciplineDTO) {
        // Preiau codul disciplinei din DTO si creez URL-ul pentru a face un request catre celalalt serviciu REST
        String disciplineCode = disciplineDTO.getCode();
        String url = "http://localhost:8080/api/academicdb/disciplines/" + disciplineCode;

        // Trimit un GET catre celalalt serviciu sa verific daca exista disciplina corespunzatoare
        try {
            restTemplate.getForObject(url, DisciplineDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            // Daca nu exista disciplina cu acest cod, returnez 404
            return ResponseEntity.notFound().build();
        }

        DisciplineDTO createdDiscipline = disciplineService.createDiscipline(disciplineDTO);
        return ResponseEntity.ok(createdDiscipline);
    }

    @PatchMapping("/{code}")
    public ResponseEntity<DisciplineDTO> updateDiscipline(
            @PathVariable String code,
            @RequestBody DisciplineDTO disciplineDTO) {
        DisciplineDTO updatedDiscipline = disciplineService.updateDiscipline(code, disciplineDTO);
        if (updatedDiscipline != null) {
            return ResponseEntity.ok(updatedDiscipline);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    //TODO FILE UPLOAD!! VEZI IN CHAT


    @DeleteMapping
    public ResponseEntity<Void> deleteDiscipline(@RequestParam String code) {
        disciplineService.deleteDisciplineByCode(code);
        return ResponseEntity.noContent().build();
    }
}
