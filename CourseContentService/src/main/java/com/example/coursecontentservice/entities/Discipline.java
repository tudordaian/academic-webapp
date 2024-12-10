package com.example.coursecontentservice.entities;

import com.example.coursecontentservice.dto.DisciplineDTO;
import com.example.coursecontentservice.dto.ResourceFile;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.Map;

//TODO vezi daca o sa te incurce mai tare @JsonInclude

@Document(collection = "disciplines")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Discipline {
    @Id
    private String id;

    @Indexed(unique = true)
    private String code;

    private String name;

    private Map<String, Integer> evaluations;

    @Nullable
    private List<ResourceFile> course_resources;

    @Nullable
    private List<ResourceFile> lab_resources;

    public Discipline(DisciplineDTO disciplineDTO) {
        this.id = disciplineDTO.getId();
        this.name = disciplineDTO.getName();
        this.code = disciplineDTO.getCode();
        this.evaluations = disciplineDTO.getEvaluations();
        this.course_resources = disciplineDTO.getCourse_resources();
        this.lab_resources = disciplineDTO.getLab_resources();
    }
}
