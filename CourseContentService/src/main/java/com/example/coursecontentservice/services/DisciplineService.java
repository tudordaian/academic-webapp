package com.example.coursecontentservice.services;


import com.example.coursecontentservice.dto.DisciplineDTO;
import com.example.coursecontentservice.entities.Discipline;
import com.example.coursecontentservice.entities.GenericMapper;
import com.example.coursecontentservice.repositories.DisciplineRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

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

    public DisciplineDTO createDiscipline(DisciplineDTO disciplineDTO) {
        Discipline discipline = new Discipline(disciplineDTO);
        discipline = disciplineRepository.save(discipline);
        return mapper.mapEntityToDto(discipline, DisciplineDTO::new);
    }

    public DisciplineDTO updateDiscipline(String code, DisciplineDTO disciplineDTO) {
        Discipline existingDiscipline = disciplineRepository.findByCode(code).orElse(null);
        if (existingDiscipline != null) {
            if(disciplineDTO != null) {
                existingDiscipline.setName(disciplineDTO.getName());
                existingDiscipline.setCode(disciplineDTO.getCode());
                existingDiscipline.setEvaluations(disciplineDTO.getEvaluations());
                existingDiscipline.setCourse_resources(disciplineDTO.getCourse_resources());
                existingDiscipline.setLab_resources(disciplineDTO.getLab_resources());
            }
            Discipline updatedDiscipline = disciplineRepository.save(existingDiscipline);
            return mapper.mapEntityToDto(updatedDiscipline, DisciplineDTO::new);
        } else {
            return null;
        }
    }

    public void uploadFiles(String code, List<MultipartFile> courseFiles, List<MultipartFile> labFiles) {
        //TODO de facut legatura intre fisiere si disciplina
        Discipline discipline = disciplineRepository.findByCode(code).orElseThrow(() -> new RuntimeException("Discipline not found"));
        saveFiles(courseFiles);
        saveFiles(labFiles);
    }

    private void saveFiles(List<MultipartFile> files) {
        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                validateFile(file);
                try {
                    String fileName = file.getOriginalFilename();
                    Path targetLocation = fileStorageLocation.resolve(fileName != null ? fileName : "MISSING FILENAME");
                    Files.copy(file.getInputStream(), targetLocation);
                } catch (IOException ex) {
                    throw new RuntimeException("Could not store file " + file.getOriginalFilename(), ex);
                }
            }
        }
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("Failed to store empty file " + file.getOriginalFilename());
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new RuntimeException("File size exceeds 10 MB " + file.getOriginalFilename());
        }
    }

    public void deleteDisciplineByCode(String code) {
        disciplineRepository.deleteByCode(code);
    }
}
