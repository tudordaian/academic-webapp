package com.example.coursecontentservice.services;


import com.example.coursecontentservice.dto.DisciplineDTO;
import com.example.coursecontentservice.dto.ResourceFile;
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
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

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

    public Resource downloadFile(String filename) {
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

    public void uploadFiles(String code, List<MultipartFile> courseFiles, List<MultipartFile> labFiles, List<String> courseTitles, List<String> labTitles) {
        Discipline discipline = disciplineRepository.findByCode(code).orElseThrow(() -> new RuntimeException("Discipline not found"));

        List<ResourceFile> courseResources = discipline.getCourse_resources();
        List<ResourceFile> labResources = discipline.getLab_resources();
        if (courseResources == null) {
            courseResources = new ArrayList<>();
        }
        if (labResources == null) {
            labResources = new ArrayList<>();
        }

        courseResources.addAll(saveFiles(courseFiles, courseTitles));
        labResources.addAll(saveFiles(labFiles, labTitles));

        discipline.setCourse_resources(courseResources);
        discipline.setLab_resources(labResources);
        disciplineRepository.save(discipline);
    }

    private List<ResourceFile> saveFiles(List<MultipartFile> files, List<String> titles) {
        List<ResourceFile> resources = new ArrayList<>();
        if (files != null && !files.isEmpty()) {
            for (int i = 0; i < files.size(); i++) {
                MultipartFile file = files.get(i);
                validateFile(file);
                try {
                    String fileName = file.getOriginalFilename();
                    Path targetLocation = fileStorageLocation.resolve(fileName != null ? fileName : "MISSING FILENAME");
                    Files.copy(file.getInputStream(), targetLocation);
                    String fileUrl = "/api/mongodb/disciplines/file?filename=" + fileName;
                    resources.add(new ResourceFile(titles.get(i), fileUrl));
                } catch (IOException ex) {
                    throw new RuntimeException("Could not store file " + file.getOriginalFilename(), ex);
                }
            }
        }
        return resources;
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("Failed to store empty file " + file.getOriginalFilename());
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new RuntimeException("File size exceeds 10 MB " + file.getOriginalFilename());
        }
    }

    public boolean deleteDisciplineByCode(String code) {
        if(disciplineRepository.findByCode(code).isPresent()) {
            deleteAssociatedFiles(code);
            disciplineRepository.deleteByCode(code);
            return true;
        } else {
            return false;
        }
    }

    private void deleteAssociatedFiles(String code) {
        try (Stream<Path> paths = Files.list(fileStorageLocation)) {
            paths.filter(path -> path.getFileName().toString().toLowerCase().startsWith(code.toLowerCase() + "_"))
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            throw new RuntimeException("Failed to delete file: " + path, e);
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException("Failed to list files in directory: " + fileStorageLocation, e);
        }
    }
}
