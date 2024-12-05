package com.example.coursecontentservice.controllers;

import com.example.coursecontentservice.dto.DisciplineDTO;
import org.springframework.core.io.Resource;
import com.example.coursecontentservice.services.DisciplineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mongodb/disciplines")
public class DisciplineController {
    private final DisciplineService disciplineService;

    public DisciplineController(DisciplineService disciplineService) {
        this.disciplineService = disciplineService;
    }

    @GetMapping("/{code}")
    public ResponseEntity<DisciplineDTO> getDisciplineByCode(@PathVariable String code) {
        DisciplineDTO disciplineDTO = disciplineService.findByCode(code);
        if(disciplineDTO != null) {
            return ResponseEntity.ok(disciplineDTO);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/file/{filename}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename) {
        Resource resource = disciplineService.getFile(filename);
        if (resource != null) {
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
