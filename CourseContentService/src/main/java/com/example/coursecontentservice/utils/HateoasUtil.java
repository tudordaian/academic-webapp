package com.example.coursecontentservice.utils;

import com.example.coursecontentservice.controllers.DisciplineController;
import com.example.coursecontentservice.dto.DisciplineDTO;
import com.example.coursecontentservice.dto.ResourceFile;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class HateoasUtil {

    public static EntityModel<DisciplineDTO> toDisciplineEntityModel(DisciplineDTO disciplineDTO) {
        // Self link
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .getDisciplineByCode(disciplineDTO.getCode())).withSelfRel().withType("GET");
        // Post link
        Link postLink = Link.of("http://localhost:8080/api/mongodb/disciplines/" + disciplineDTO.getCode())
                .withRel("create").withType("POST");
        // Update link
        Link updateLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .updateDiscipline(disciplineDTO.getCode(), disciplineDTO)).withRel("update").withType("PATCH");
        // Upload file link
        Link uploadFileLink = Link.of("http://localhost:8080/api/mongodb/disciplines/upload/" + disciplineDTO.getCode())
                .withRel("upload-file").withType("POST");
        // Delete link
        Link deleteLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(DisciplineController.class)
                .deleteDiscipline(disciplineDTO.getCode())).withRel("delete").withType("DELETE");

        return EntityModel.of(disciplineDTO, selfLink, postLink, updateLink, uploadFileLink, deleteLink);
    }

    public static List<ResourceFile> saveFiles(Path fileStorageLocation, String code, List<MultipartFile> files, List<String> titles) {
        List<ResourceFile> resources = new ArrayList<>();
        if (files != null && !files.isEmpty()) {
            for (int i = 0; i < files.size(); i++) {
                MultipartFile file = files.get(i);
                validateFile(file);
                try {
                    // Store files locally in the filesystem
                    String fileName = file.getOriginalFilename();
                    Path targetLocation = fileStorageLocation.resolve(fileName != null ? fileName : "MISSING FILENAME");
                    Files.copy(file.getInputStream(), targetLocation);
                    String fileUrl = "/api/mongodb/disciplines/file/" + code + "?filename=" + fileName;
                    String deleteFileUrl = "/api/mongodb/disciplines/deletefile/" + code + "?filename=" + fileName;
                    resources.add(new ResourceFile(titles.get(i), fileUrl, deleteFileUrl));
                } catch (IOException ex) {
                    throw new RuntimeException("Could not store file " + file.getOriginalFilename(), ex);
                }
            }
        }
        return resources;
    }

    private static void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("Failed to store empty file " + file.getOriginalFilename());
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new RuntimeException("File size exceeds 10 MB " + file.getOriginalFilename());
        }
    }
}
