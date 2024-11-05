package com.example.moodle.services;

import com.example.moodle.dto.DisciplineDTO;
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
    private final DisciplineRepository disciplineRepository;
    private final ProfessorService professorService;
    private final StudentService studentService;
    private final GenericMapper<DisciplineDTO, Discipline> mapper = new GenericMapper<>();

    public DisciplineService(DisciplineRepository disciplineRepository,
                             ProfessorService professorService,
                             StudentService studentService) {
        this.disciplineRepository = disciplineRepository;
        this.professorService = professorService;
        this.studentService = studentService;
    }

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

    public DisciplineDTO createOrUpdateDiscipline(String code, DisciplineDTO disciplineDTO) {
        Discipline discipline = disciplineRepository.findByCode(code).orElseGet(Discipline::new);
        discipline.setCode(code);
        discipline.setDisciplineName(disciplineDTO.getDisciplineName());
        discipline.setStudyYear(disciplineDTO.getStudyYear());
        discipline.setDisciplineType(DisciplineType.valueOf(disciplineDTO.getDisciplineType()));
        discipline.setDisciplineCategory(DisciplineCategory.valueOf(disciplineDTO.getDisciplineCategory()));
        discipline.setExamType(ExamType.valueOf(disciplineDTO.getExamType()));

        Optional<Professor> professorOptional = professorService.getProfessorEntityById(disciplineDTO.getDisciplineOwnerId());
        if (professorOptional.isPresent()) {
            Professor professor = professorOptional.get();
            discipline.setDisciplineOwner(professor);
            professor.addDiscipline(discipline);
            professorService.save(professor);
        } else {
            throw new IllegalArgumentException("Invalid disciplineOwnerId: " + disciplineDTO.getDisciplineOwnerId());
        }

        Discipline savedDiscipline = disciplineRepository.save(discipline);
        studentService.addDisciplineToStudentsByStudyYear(savedDiscipline.getCode(), savedDiscipline.getStudyYear());

        return new DisciplineDTO(savedDiscipline);
    }

    public boolean deleteDiscipline(String code) {
        Optional<Discipline> disciplineOptional = disciplineRepository.findByCode(code);
        if (disciplineOptional.isPresent()) {
            studentService.deleteAssociationsByDisciplineCode(code);
            Discipline discipline = disciplineOptional.get();
            Professor professor = discipline.getDisciplineOwner();
            if (professor != null) {
                professor.getDisciplines().remove(discipline);
                professorService.save(professor);
            }
            disciplineRepository.delete(discipline);
            return true;
        } else {
            return false;
        }
    }
}
