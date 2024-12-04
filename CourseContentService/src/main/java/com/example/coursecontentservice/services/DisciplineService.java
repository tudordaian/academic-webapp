package com.example.coursecontentservice.services;


import com.example.coursecontentservice.dto.DisciplineDTO;
import com.example.coursecontentservice.entities.Discipline;
import com.example.coursecontentservice.entities.GenericMapper;
import com.example.coursecontentservice.repositories.DisciplineRepository;
import org.springframework.stereotype.Service;

@Service
public class DisciplineService {
    private final DisciplineRepository disciplineRepository;
    private final GenericMapper<DisciplineDTO, Discipline> mapper = new GenericMapper<>();

    public DisciplineService(DisciplineRepository disciplineRepository) {
        this.disciplineRepository = disciplineRepository;
    }

    public DisciplineDTO findByCode(String code) {
        Discipline discipline = disciplineRepository.findByCode(code);
        return discipline != null? mapper.mapEntityToDto(discipline, DisciplineDTO::new) : null;
    }

}
