package com.example.moodle.services;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.ProfessorDTO;
import com.example.moodle.entities.GenericMapper;
import com.example.moodle.entities.Professor;
import com.example.moodle.enums.AssociationType;
import com.example.moodle.enums.TeachingQualification;
import com.example.moodle.exceptions.DuplicateEmailException;
import com.example.moodle.exceptions.InvalidAssociationException;
import com.example.moodle.exceptions.InvalidTeachingQualificationException;
import com.example.moodle.repositories.DisciplineRepository;
import com.example.moodle.repositories.ProfessorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProfessorService {
    private final ProfessorRepository professorRepository;
    private final DisciplineRepository disciplineRepository;
    private final GenericMapper<ProfessorDTO, Professor> mapper = new GenericMapper<>();

    public ProfessorService(ProfessorRepository professorRepository,
                            DisciplineRepository disciplineRepository) {
        this.professorRepository = professorRepository;
        this.disciplineRepository = disciplineRepository;
    }

    public List<ProfessorDTO> getAllProfessors(int page, int size, String qualification, String firstName) {
        Page<Professor> professorPage;
        if (qualification != null && !qualification.isEmpty()) {
            try {
                TeachingQualification.valueOf(qualification);
            } catch (IllegalArgumentException e) {
                throw new InvalidTeachingQualificationException("Invalid teaching qualification: " + qualification);
            }
            if (firstName != null && !firstName.isEmpty()) {
                professorPage = professorRepository.findByTeachingQualificationAndFirstNameContainingIgnoreCase(
                        TeachingQualification.valueOf(qualification), firstName, PageRequest.of(page, size));
            } else {
                professorPage = professorRepository.findByTeachingQualification(
                        TeachingQualification.valueOf(qualification), PageRequest.of(page, size));
            }
        } else if (firstName != null && !firstName.isEmpty()) {
            professorPage = professorRepository.findByNameContainingIgnoreCase(firstName, PageRequest.of(page, size));
        } else {
            professorPage = professorRepository.findAll(PageRequest.of(page, size));
        }
        List<Professor> professors = professorPage.getContent();
        return professors.stream()
                .map(ProfessorDTO::new)
                .collect(Collectors.toList());
    }

    public Optional<Professor> getProfessorEntityById(long id) {
        return professorRepository.findById(id);
    }

    public Optional<ProfessorDTO> getProfessorByUsername(String username) {
        return professorRepository.findByEmail(username)
                .map(entity -> mapper.mapEntityToDto(entity, ProfessorDTO::new));
    }

    public Optional<ProfessorDTO> getProfessorById(long id) {
        return professorRepository.findById(id)
                .map(entity -> mapper.mapEntityToDto(entity, ProfessorDTO::new));
    }

    public Long findIdByEmail(String email) {
        return professorRepository.findIdByEmail(email);
    }

    public String findEmailById(Long id) {
        return professorRepository.findEmailById(id);
    }

    public boolean ownsDiscipline(Long professorId, String disciplineCode) {
        return disciplineRepository.existsByDisciplineOwnerIdAndCode(professorId, disciplineCode);
    }

    public Optional<List<DisciplineDTO>> getDisciplinesByProfessorId(Long id) {
        List<DisciplineDTO> disciplines = professorRepository.findDisciplinesByProfessorId(id);
        return disciplines.isEmpty() ? Optional.empty() : Optional.of(disciplines);
    }


    public void save(Professor professor) {
        professorRepository.save(professor);
    }

    public ProfessorDTO createProfessor(ProfessorDTO professorDTO) {
        validateInput(professorDTO);
        Professor professor = new Professor();
        professor.setFirstName(professorDTO.getFirstName());
        professor.setLastName(professorDTO.getLastName());
        professor.setEmail(professorDTO.getEmail());
        professor.setTeachingQualification(TeachingQualification.valueOf(professorDTO.getTeachingQualification()));
        professor.setAssociationType(AssociationType.valueOf(professorDTO.getAssociationType()));
        professor.setAffiliation(professorDTO.getAffiliation());

        Professor savedProfessor = professorRepository.save(professor);
        return new ProfessorDTO(savedProfessor);
    }

    public Optional<ProfessorDTO> updateProfessor(Long id, ProfessorDTO professorDTO) {
        validateInput(professorDTO);
        return professorRepository.findById(id).map(professor -> {
            if (professorDTO.getFirstName() != null) {
                professor.setFirstName(professorDTO.getFirstName());
            }
            if (professorDTO.getLastName() != null) {
                professor.setLastName(professorDTO.getLastName());
            }
            if (professorDTO.getTeachingQualification() != null) {
                professor.setTeachingQualification(TeachingQualification.valueOf(professorDTO.getTeachingQualification()));
            }
            if (professorDTO.getAssociationType() != null) {
                professor.setAssociationType(AssociationType.valueOf(professorDTO.getAssociationType()));
            }
            if (professorDTO.getAffiliation() != null) {
                professor.setAffiliation(professorDTO.getAffiliation());
            }

            Professor savedProfessor = professorRepository.save(professor);
            return new ProfessorDTO(savedProfessor);
        });
    }

    public boolean deleteProfessor(Long id) {
        if (professorRepository.existsById(id)) {
            professorRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }

    public void validateInput(ProfessorDTO professorDTO) {
        if (professorDTO.getEmail() != null && professorRepository.existsByEmail(professorDTO.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + professorDTO.getEmail());
        }
        if (professorDTO.getTeachingQualification() != null) {
            try {
                TeachingQualification.valueOf(professorDTO.getTeachingQualification());
            } catch (IllegalArgumentException e) {
                throw new InvalidTeachingQualificationException("Invalid teaching qualification: " + professorDTO.getTeachingQualification());
            }
        }
        if (professorDTO.getAssociationType() != null) {
            try {
                AssociationType.valueOf(professorDTO.getAssociationType());
            } catch (IllegalArgumentException e) {
                throw new InvalidAssociationException("Invalid association type: " + professorDTO.getAssociationType());
            }
        }
    }
}