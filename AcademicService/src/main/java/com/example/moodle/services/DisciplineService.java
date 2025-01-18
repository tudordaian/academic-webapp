package com.example.moodle.services;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.StudentDTO;
import com.example.moodle.entities.Discipline;
import com.example.moodle.entities.GenericMapper;
import com.example.moodle.entities.Professor;
import com.example.moodle.enums.*;
import com.example.moodle.exceptions.*;
import com.example.moodle.repositories.DisciplineRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DisciplineService {
    private final DisciplineRepository disciplineRepository;
    private final ProfessorService professorService;
    private final StudentService studentService;
    private final GenericMapper<DisciplineDTO, Discipline> mapper = new GenericMapper<>();
    private final RestTemplate restTemplate;

    public DisciplineService(DisciplineRepository disciplineRepository,
                             ProfessorService professorService,
                             StudentService studentService,
                             RestTemplate restTemplate) {
        this.disciplineRepository = disciplineRepository;
        this.professorService = professorService;
        this.studentService = studentService;
        this.restTemplate = restTemplate;
    }

    public List<DisciplineDTO> getAllDisciplines(int page, int size, String type, String category) {
        Page<Discipline> disciplinePage;
        if (type != null && !type.isEmpty()) {
            try {
                DisciplineType.valueOf(type);
            } catch (IllegalArgumentException e) {
                throw new InvalidDisciplineTypeException("Invalid discipline type: " + type);
            }
            if (category != null && !category.isEmpty()) {
                try {
                    DisciplineCategory.valueOf(category);
                } catch (IllegalArgumentException e) {
                    throw new InvalidDisciplineCategoryException("Invalid discipline category: " + category);
                }
                disciplinePage = disciplineRepository.findByDisciplineTypeAndDisciplineCategory(
                        DisciplineType.valueOf(type), DisciplineCategory.valueOf(category), PageRequest.of(page, size));
            } else {
                disciplinePage = disciplineRepository.findByDisciplineType(
                        DisciplineType.valueOf(type), PageRequest.of(page, size));
            }
        } else if (category != null && !category.isEmpty()) {
            try {
                DisciplineCategory.valueOf(category);
            } catch (IllegalArgumentException e) {
                throw new InvalidDisciplineCategoryException("Invalid discipline category: " + category);
            }
            disciplinePage = disciplineRepository.findByDisciplineCategory(
                    DisciplineCategory.valueOf(category), PageRequest.of(page, size));
        } else {
            disciplinePage = disciplineRepository.findAll(PageRequest.of(page, size));
        }
        List<Discipline> disciplines = disciplinePage.getContent();
        return disciplines.stream()
                .map(DisciplineDTO::new)
                .collect(Collectors.toList());
    }

    public Optional<DisciplineDTO> getDisciplineByCode(String code) {
        return disciplineRepository.findByCode(code)
                .map(discipline -> mapper.mapEntityToDto(discipline, DisciplineDTO::new));
    }

    public Optional<List<StudentDTO>> getStudentsByDisciplineCode(String code) {
        List<StudentDTO> students = disciplineRepository.findStudentsByDisciplineCode(code);
        return students.isEmpty() ? Optional.empty() : Optional.of(students);
    }

    public DisciplineDTO createOrUpdateDiscipline(Long professorId, DisciplineDTO disciplineDTO, HttpServletRequest request) {
        validateInput(disciplineDTO);
        Discipline discipline = disciplineRepository.findByCode(disciplineDTO.getCode()).orElseGet(Discipline::new);
        discipline.setCode(disciplineDTO.getCode());
        if (disciplineDTO.getDisciplineName() != null) {
            discipline.setDisciplineName(disciplineDTO.getDisciplineName());
        }
        if (disciplineDTO.getStudyYear() != 0) {
            discipline.setStudyYear(disciplineDTO.getStudyYear());
        }
        if (disciplineDTO.getDisciplineType() != null) {
            discipline.setDisciplineType(DisciplineType.valueOf(disciplineDTO.getDisciplineType()));
        }
        if (disciplineDTO.getDisciplineCategory() != null) {
            discipline.setDisciplineCategory(DisciplineCategory.valueOf(disciplineDTO.getDisciplineCategory()));
        }
        if (disciplineDTO.getExamType() != null) {
            discipline.setExamType(ExamType.valueOf(disciplineDTO.getExamType()));
        }
        Professor professor = professorService.getProfessorEntityById(professorId)
                .orElseThrow(() -> new InvalidProfessorIdException("Invalid disciplineOwnerId: " + professorId));
        discipline.setDisciplineOwner(professor);
        professor.addDiscipline(discipline);
        professorService.save(professor);
        Discipline savedDiscipline = disciplineRepository.save(discipline);
        studentService.addDisciplineToStudentsByStudyYear(savedDiscipline.getCode(), savedDiscipline.getStudyYear());

        String url = "http://course-content-mongo-service:8081/api/mongodb/disciplines/createPartial?code=" + disciplineDTO.getCode() + "&name=" + disciplineDTO.getDisciplineName();
        HttpHeaders headers = new HttpHeaders();
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            headers.set("Authorization", token);
        }
        HttpEntity<String> entity = new HttpEntity<>(headers);
        try {
            restTemplate.exchange(url, HttpMethod.POST, entity, Void.class);
        } catch (HttpClientErrorException.Conflict e) {
            // nimic
        }

        return new DisciplineDTO(savedDiscipline);
    }

    public boolean deleteDiscipline(String code) {
        Optional<Discipline> disciplineOptional = disciplineRepository.findByCode(code);
        if (disciplineOptional.isPresent()) {
            studentService.deleteAssociationsByDisciplineCode(code);
            Discipline discipline = disciplineOptional.get();
            Professor professor = discipline.getDisciplineOwner();
            if (professor != null) {
                professor.removeDiscipline(discipline);
                professorService.save(professor);
            }
            disciplineRepository.delete(discipline);
            return true;
        } else {
            return false;
        }
    }

    public void validateInput(DisciplineDTO disciplineDTO) {
        if (disciplineDTO.getDisciplineType() != null) {
            try {
                DisciplineType.valueOf(disciplineDTO.getDisciplineType());
            } catch (IllegalArgumentException e) {
                throw new InvalidDisciplineTypeException("Invalid discipline type: " + disciplineDTO.getDisciplineType());
            }
        }
        if (disciplineDTO.getDisciplineCategory() != null) {
            try {
                DisciplineCategory.valueOf(disciplineDTO.getDisciplineCategory());
            } catch (IllegalArgumentException e) {
                throw new InvalidDisciplineCategoryException("Invalid discipline category: " + disciplineDTO.getDisciplineCategory());
            }
        }
        if (disciplineDTO.getExamType() != null) {
            try {
                ExamType.valueOf(disciplineDTO.getExamType());
            } catch (IllegalArgumentException e) {
                throw new InvalidExamTypeException("Invalid exam type: " + disciplineDTO.getExamType());
            }
        }
    }
}
