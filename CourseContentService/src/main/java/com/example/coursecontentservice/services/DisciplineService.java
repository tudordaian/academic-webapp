package com.example.coursecontentservice.services;


import com.example.coursecontentservice.dto.DisciplineDTO;
import com.example.coursecontentservice.dto.ResourceFile;
import com.example.coursecontentservice.entities.Discipline;
import com.example.coursecontentservice.entities.GenericMapper;
import com.example.coursecontentservice.repositories.DisciplineRepository;
import com.example.coursecontentservice.utils.HateoasUtil;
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

    private final Path fileStorageLocation = Paths.get("/app/course_files").toAbsolutePath().normalize();

    public DisciplineService(DisciplineRepository disciplineRepository) {
        this.disciplineRepository = disciplineRepository;
    }

    public DisciplineDTO findByCode(String code) {
        Discipline discipline = disciplineRepository.findByCode(code).orElse(null);
        return discipline != null ? mapper.mapEntityToDto(discipline, DisciplineDTO::new) : null;
    }

    public DisciplineDTO createDiscipline(DisciplineDTO disciplineDTO) {
        Discipline discipline = new Discipline(disciplineDTO);
        discipline = disciplineRepository.save(discipline);
        return mapper.mapEntityToDto(discipline, DisciplineDTO::new);
    }

    public DisciplineDTO updateDiscipline(String code, DisciplineDTO disciplineDTO) {
        Discipline existingDiscipline = disciplineRepository.findByCode(code).orElse(null);
        if (existingDiscipline != null) {
            if (disciplineDTO != null) {
                if (disciplineDTO.getName() != null) {
                    existingDiscipline.setName(disciplineDTO.getName());
                }
                if (disciplineDTO.getEvaluations() != null) {
                    existingDiscipline.setEvaluations(disciplineDTO.getEvaluations());
                }
                if (disciplineDTO.getCourse_resources() != null) {
                    existingDiscipline.setCourse_resources(disciplineDTO.getCourse_resources());
                }
                if (disciplineDTO.getLab_resources() != null) {
                    existingDiscipline.setLab_resources(disciplineDTO.getLab_resources());
                }
            }
            Discipline updatedDiscipline = disciplineRepository.save(existingDiscipline);
            return mapper.mapEntityToDto(updatedDiscipline, DisciplineDTO::new);
        } else {
            return null;
        }
    }

    public Resource downloadFile(String filename) {
        try {
            Path filePath = fileStorageLocation.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            return (resource.exists() && resource.isReadable()) ? resource : null;
        } catch (Exception e) {
            return null;
        }
    }

    public void uploadFiles(String code,
                            List<MultipartFile> courseFiles,
                            List<MultipartFile> labFiles,
                            List<String> courseTitles,
                            List<String> labTitles) {
        Discipline discipline = disciplineRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Discipline not found"));

        List<ResourceFile> courseResources =
                discipline.getCourse_resources() != null ? discipline.getCourse_resources() : new ArrayList<>();
        List<ResourceFile> labResources =
                discipline.getLab_resources() != null ? discipline.getLab_resources() : new ArrayList<>();

        courseResources.addAll(saveFiles(code, courseFiles, courseTitles));
        labResources.addAll(saveFiles(code, labFiles, labTitles));

        discipline.setCourse_resources(courseResources);
        discipline.setLab_resources(labResources);
        disciplineRepository.save(discipline);
    }

    private List<ResourceFile> saveFiles(String code, List<MultipartFile> files, List<String> titles) {
        return HateoasUtil.saveFiles(fileStorageLocation, code, files, titles);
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

    public boolean deleteFile(String filename) {
        try {
            // Sterg fisierul din sistem
            Path filePath = fileStorageLocation.resolve(filename).normalize();
            Files.deleteIfExists(filePath);

            // Iterez prin documentele mongo pt a sterge si metadatele fisierului stocate in document
            List<Discipline> disciplines = disciplineRepository.findAll();
            for (Discipline discipline : disciplines) {
                boolean updated = false;

                List<ResourceFile> courseResources = discipline.getCourse_resources();
                if (courseResources != null) {
                    courseResources.removeIf(resourceFile -> resourceFile.getFile().contains(filename));
                    updated = true;
                }

                List<ResourceFile> labResources = discipline.getLab_resources();
                if (labResources != null) {
                    labResources.removeIf(resourceFile -> resourceFile.getFile().contains(filename));
                    updated = true;
                }
                if (updated) {
                    disciplineRepository.save(discipline);
                }
            }
            return true;
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file: " + filename, e);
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
