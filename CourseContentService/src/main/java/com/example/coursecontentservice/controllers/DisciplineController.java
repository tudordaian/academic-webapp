package com.example.coursecontentservice.controllers;

import com.example.coursecontentservice.dto.DisciplineDTO;
import org.springframework.core.io.Resource;
import com.example.coursecontentservice.services.DisciplineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mongodb/disciplines")
public class DisciplineController {
    private final DisciplineService disciplineService;

    public DisciplineController(DisciplineService disciplineService) {
        this.disciplineService = disciplineService;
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


    //TODO trebuie sa verifici daca ai acces la fisier. Vezi daca trb o legatura intre codul
    //TODO disciplinei si numele fisierului

    //TODO vezi daca e util sa faci cate un folder numit cu codul fiecarei materii ca sa verifici asa nuj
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
}
