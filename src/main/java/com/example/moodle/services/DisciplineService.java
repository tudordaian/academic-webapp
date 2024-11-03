package com.example.moodle.services;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.ProfessorDTO;
import com.example.moodle.entities.Discipline;
import com.example.moodle.entities.GenericMapper;
import com.example.moodle.entities.Professor;
import com.example.moodle.enums.DisciplineCategory;
import com.example.moodle.enums.DisciplineType;
import com.example.moodle.enums.ExamType;
import com.example.moodle.repositories.DisciplineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DisciplineService {
    @Autowired
    private DisciplineRepository disciplineRepository;

    @Autowired
    private ProfessorService professorService;

    private final GenericMapper<DisciplineDTO, Discipline> mapper = new GenericMapper<>();

    public Optional<List<DisciplineDTO>> getAllDisciplines(int page, int size) {
        List<DisciplineDTO> disciplines = disciplineRepository.findAll(PageRequest.of(page, size)).stream()
                .map(DisciplineDTO::new)
                .collect(Collectors.toList());
        return Optional.of(disciplines);
    }

    public Optional<DisciplineDTO> getDisciplineByCode(String code) {
        return disciplineRepository.findByCode(code)
                .map(discipline -> mapper.mapEntityToDto(discipline, DisciplineDTO::new));
    }

    public DisciplineDTO createDiscipline(String code, DisciplineDTO disciplineDTO) {
        Discipline discipline = new Discipline();
        discipline.setCode(code);
        Optional<ProfessorDTO> professorDTO = professorService.getProfessorById(disciplineDTO.getDisciplineOwnerId());
        if (professorDTO.isPresent()) {
            Professor professor = new Professor(professorDTO.get());
            discipline.setDisciplineOwner(professor);
        } else {
            throw new IllegalArgumentException("Invalid disciplineOwnerId: " + disciplineDTO.getDisciplineOwnerId());
        }
        discipline.setDisciplineName(disciplineDTO.getDisciplineName());
        discipline.setStudyYear(disciplineDTO.getStudyYear());
        discipline.setDisciplineType(DisciplineType.valueOf(disciplineDTO.getDisciplineType()));
        discipline.setDisciplineCategory(DisciplineCategory.valueOf(disciplineDTO.getDisciplineCategory()));
        discipline.setExamType(ExamType.valueOf(disciplineDTO.getExamType()));

        Discipline savedDiscipline = disciplineRepository.save(discipline);
        return new DisciplineDTO(savedDiscipline);
    }

    public Optional<DisciplineDTO> updateDiscipline(String code, DisciplineDTO disciplineDTO) {
        return disciplineRepository.findByCode(code).map(discipline -> {
            discipline.setCode(code);
            discipline.setDisciplineName(disciplineDTO.getDisciplineName());
            discipline.setStudyYear(disciplineDTO.getStudyYear());
            discipline.setDisciplineType(DisciplineType.valueOf(disciplineDTO.getDisciplineType()));
            discipline.setDisciplineCategory(DisciplineCategory.valueOf(disciplineDTO.getDisciplineCategory()));
            discipline.setExamType(ExamType.valueOf(disciplineDTO.getExamType()));

            Discipline savedDiscipline = disciplineRepository.save(discipline);
            return new DisciplineDTO(savedDiscipline);
        });
    }

    public boolean deleteDiscipline(String code) {
        Optional<Discipline> discipline = disciplineRepository.findByCode(code);
        if (discipline.isPresent()) {
            disciplineRepository.delete(discipline.get());
            return true;
        } else {
            return false;
        }
    }
}
