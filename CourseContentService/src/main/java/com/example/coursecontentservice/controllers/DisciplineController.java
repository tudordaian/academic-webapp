package com.example.coursecontentservice.controllers;

import com.example.coursecontentservice.dto.DisciplineDTO;
import com.example.coursecontentservice.utils.HateoasUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import com.example.coursecontentservice.services.DisciplineService;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.FileAlreadyExistsException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/mongodb/disciplines")
@SecurityRequirement(name = "bearerAuth")
//@CrossOrigin(origins="http://localhost:3001")
public class DisciplineController {

    private final DisciplineService disciplineService;

    private final RestTemplate restTemplate;    // Pentru a face request-uri catre celalalt serviciu REST

    public DisciplineController(DisciplineService disciplineService, RestTemplate restTemplate) {
        this.disciplineService = disciplineService;
        this.restTemplate = restTemplate;
    }

    @GetMapping
    public ResponseEntity<EntityModel<DisciplineDTO>> getDisciplineByCode(@RequestParam String code) {
        DisciplineDTO disciplineDTO = disciplineService.findByCode(code);
        if(disciplineDTO != null) {
            return ResponseEntity.ok(HateoasUtil.toDisciplineEntityModel(disciplineDTO));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/file/{code}")
    public ResponseEntity<Resource> getFile(@RequestParam String filename) {
        Resource resource = disciplineService.downloadFile(filename);
        if (resource != null) {
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{code}")
    public ResponseEntity<EntityModel<DisciplineDTO>> createDiscipline(@RequestBody DisciplineDTO disciplineDTO, HttpServletRequest request) {

        // Preiau codul disciplinei din DTO si creez URL ul pentru a face un request catre celalalt serviciu REST
        String disciplineCode = disciplineDTO.getCode();
        String url = "http://academic-sql-service:8080/api/academicdb/disciplines/" + disciplineCode;

        // Preiau tokenul jwt din headerul requestului
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);
            HttpEntity<String> httpEntity = new HttpEntity<>(headers);

            // Trimit un GET catre celalalt serviciu sa verific daca exista disciplina corespunzatoare
            try {
                restTemplate.exchange(url, HttpMethod.GET, httpEntity, DisciplineDTO.class);
            } catch (HttpClientErrorException.NotFound e) {
                return ResponseEntity.notFound().build();
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Verific daca nu cumva exista deja o disciplina cu acest cod in Mongo
        if(disciplineService.findByCode(disciplineCode) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        } else {
            DisciplineDTO createdDiscipline = disciplineService.createDiscipline(disciplineDTO);
            return ResponseEntity.ok(HateoasUtil.toDisciplineEntityModel(createdDiscipline));
        }
    }


    @PostMapping("/createPartial")
    public ResponseEntity<EntityModel<DisciplineDTO>> createPartialDiscipline(
            @RequestParam String code,
            @RequestParam String name) {

        // Verific daca exista deja disciplina
        if (disciplineService.findByCode(code) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        DisciplineDTO disciplineDTO = new DisciplineDTO();
        disciplineDTO.setCode(code);
        disciplineDTO.setName(name);
        DisciplineDTO createdDiscipline = disciplineService.createDiscipline(disciplineDTO);

        return ResponseEntity.ok(HateoasUtil.toDisciplineEntityModel(createdDiscipline));
    }


    @PatchMapping(value = "/{code}", consumes = {"application/json"})
    public ResponseEntity<EntityModel<DisciplineDTO>> updateDiscipline(
            @PathVariable String code,
            @RequestBody DisciplineDTO disciplineDTO) {
        DisciplineDTO updatedDiscipline = disciplineService.updateDiscipline(code, disciplineDTO);
        if (updatedDiscipline != null) {
            return ResponseEntity.ok(HateoasUtil.toDisciplineEntityModel(updatedDiscipline));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/upload/{code}")
    public ResponseEntity<String> uploadFiles(
            @PathVariable String code,
            @RequestPart(value = "course_files", required = false) List<MultipartFile> courseFiles,
            @RequestPart(value = "course_titles", required = false) String courseTitlesJson,
            @RequestPart(value = "lab_files", required = false) List<MultipartFile> labFiles,
            @RequestPart(value = "lab_titles", required = false) String labTitlesJson) {
        List<String> courseTitles = convertJsonToList(courseTitlesJson);
        List<String> labTitles = convertJsonToList(labTitlesJson);

        // Verific daca disciplina exista inainte sa i adaug fisiere
        if(disciplineService.findByCode(code) == null) {
            return ResponseEntity.notFound().build();
        }

        if ((courseFiles != null && courseFiles.size() != courseTitles.size()) ||
                (labFiles != null && labFiles.size() != labTitles.size())) {
            return ResponseEntity.badRequest().body("Each file must have a corresponding title.");
        }

        disciplineService.uploadFiles(code, courseFiles, labFiles, courseTitles, labTitles);
        return ResponseEntity.ok().build();
    }

    // metoda pentru a converti parametrii json in liste pt materiale curs/lab de la uploadFiles
    private List<String> convertJsonToList(String json) {
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert JSON to list", e);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Void> deleteDiscipline(@RequestParam String code) {
        if(disciplineService.deleteDisciplineByCode(code)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/deletefile/{code}")
    public ResponseEntity<Void> deleteFile(@RequestParam String filename) {
        if (disciplineService.deleteFile(filename)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @ExceptionHandler(FileAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<String> handleFileAlreadyExistsException(FileAlreadyExistsException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("File already exists.");
    }
}
