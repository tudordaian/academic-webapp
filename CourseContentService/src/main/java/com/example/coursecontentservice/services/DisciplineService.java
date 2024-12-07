package com.example.coursecontentservice.services;


import com.example.coursecontentservice.dto.DisciplineDTO;
import com.example.coursecontentservice.entities.Discipline;
import com.example.coursecontentservice.entities.GenericMapper;
import com.example.coursecontentservice.repositories.DisciplineRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class DisciplineService {
    private final DisciplineRepository disciplineRepository;
    private final GenericMapper<DisciplineDTO, Discipline> mapper = new GenericMapper<>();
    private final Path fileStorageLocation = Paths.get("CourseContentService/src/main/resources/course").toAbsolutePath().normalize();

    public DisciplineService(DisciplineRepository disciplineRepository) {
        this.disciplineRepository = disciplineRepository;
    }

    public DisciplineDTO findByCode(String code) {
        Discipline discipline = disciplineRepository.findByCode(code).orElse(null);
        return discipline != null? mapper.mapEntityToDto(discipline, DisciplineDTO::new) : null;
    }

    public Resource getFile(String filename) {
        try {
            Path filePath = fileStorageLocation.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
}
