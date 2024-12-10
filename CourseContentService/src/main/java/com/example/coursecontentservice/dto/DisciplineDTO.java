package com.example.coursecontentservice.dto;

import com.example.coursecontentservice.entities.Discipline;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DisciplineDTO {
    @Id
    private String id;
    private String name;
    private String code;
    private Map<String, Integer> evaluations;
    private List<ResourceFile> course_resources;
    private List<ResourceFile> lab_resources;

    public DisciplineDTO(Discipline discipline) {
        this.id = discipline.getId();
        this.name = discipline.getName();
        this.code = discipline.getCode();
        this.evaluations = discipline.getEvaluations();
        this.course_resources = discipline.getCourse_resources();
        this.lab_resources = discipline.getLab_resources();
    }
}
