package com.example.moodle.services;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.StudentDTO;
import com.example.moodle.entities.GenericMapper;
import com.example.moodle.entities.Student;
import com.example.moodle.enums.AcademicDegree;
import com.example.moodle.exceptions.*;
import com.example.moodle.repositories.StudentRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StudentService {
    private final StudentRepository studentRepository;
    private final GenericMapper<StudentDTO, Student> mapper = new GenericMapper<>();

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<StudentDTO> getAllStudents(int page, int size) {
        return studentRepository.findAll(PageRequest.of(page, size)).stream()
                .map(StudentDTO::new)
                .collect(Collectors.toList());
    }

    public Optional<StudentDTO> getStudentByUsername(String username) {
        return studentRepository.findByEmail(username)
                .map(entity -> mapper.mapEntityToDto(entity, StudentDTO::new));
    }

    public Optional<StudentDTO> getStudentById(Long id) {
        return studentRepository.findById(id)
                .map(entity -> mapper.mapEntityToDto(entity, StudentDTO::new));
    }

    public Long findIdByEmail(String email) {
        return studentRepository.findIdByEmail(email);
    }

    public String findEmailById(Long id) {
        return studentRepository.findEmailById(id);
    }

    public boolean isStudentEnrolledInCourse(Long studentId, String courseCode) {
        return studentRepository.isStudentEnrolledInCourse(studentId, courseCode);
    }

    public Optional<List<DisciplineDTO>> getDisciplinesByStudentId(Long id) {
        List<DisciplineDTO> disciplines = studentRepository.findDisciplinesByStudentId(id);
        return disciplines.isEmpty() ? Optional.empty() : Optional.of(disciplines);
    }

    @Transactional
    public void addDisciplineToStudentsByStudyYear(String disciplineCode, int studyYear) {
        studentRepository.addStudentsToNewDiscipline(disciplineCode, studyYear);
    }

    @Transactional
    public void deleteAssociationsByDisciplineCode(String disciplineCode) {
        studentRepository.deleteAssociationsByDisciplineCode(disciplineCode);
    }

    public StudentDTO createStudent(StudentDTO studentDTO) {
        validateInput(studentDTO);

        Student student = new Student();
        student.setFirstName(studentDTO.getFirstName());
        student.setLastName(studentDTO.getLastName());
        student.setEmail(studentDTO.getEmail());
        student.setAcademicDegree(AcademicDegree.valueOf(studentDTO.getAcademicDegree()));
        student.setStudyYear(studentDTO.getStudyYear());
        student.setGroup(studentDTO.getGroup());

        Student savedStudent = studentRepository.save(student);
        studentRepository.addDisciplinesToNewStudent(Long.valueOf(savedStudent.getId()), savedStudent.getStudyYear());
        return new StudentDTO(savedStudent);
    }

    public Optional<StudentDTO> updateStudent(Long id, StudentDTO studentDTO) {
        validateInput(studentDTO);
        return studentRepository.findById(id).map(student -> {
            boolean studyYearChanged = false;

            if (studentDTO.getFirstName() != null) {
                student.setFirstName(studentDTO.getFirstName());
            }
            if (studentDTO.getLastName() != null) {
                student.setLastName(studentDTO.getLastName());
            }
            if (studentDTO.getAcademicDegree() != null) {
                student.setAcademicDegree(AcademicDegree.valueOf(studentDTO.getAcademicDegree()));
            }
            if (studentDTO.getStudyYear() != null && !studentDTO.getStudyYear().equals(student.getStudyYear())) {
                student.setStudyYear(studentDTO.getStudyYear());
                studyYearChanged = true;
            }
            if (studentDTO.getGroup() != null) {
                student.setGroup(studentDTO.getGroup());
            }

            Student savedStudent = studentRepository.save(student);

            // Daca schimb anul de studiu actualizez si disciplinele asociate studentului
            if (studyYearChanged) {
                studentRepository.deleteAssociationsByStudentId(id);
                studentRepository.addDisciplinesToNewStudent(id, student.getStudyYear());
            }

            return new StudentDTO(savedStudent);
        });
    }

    public boolean deleteStudent(Long id) {
        if (studentRepository.existsById(id)) {
            studentRepository.deleteAssociationsByStudentId(id);
            studentRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }

    public void validateInput(StudentDTO studentDTO) {
        if (studentDTO.getEmail() != null && studentRepository.existsByEmail(studentDTO.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + studentDTO.getEmail());
        }
        if (studentDTO.getGroup() != null && (studentDTO.getGroup() < 1101 || studentDTO.getGroup() > 1511)) {
            throw new InvalidGroupNumberException("Invalid group number: " + studentDTO.getGroup());
        }
        if (studentDTO.getStudyYear() != null && (studentDTO.getStudyYear() < 1 || studentDTO.getStudyYear() > 5)) {
            throw new InvalidStudyYearException("Invalid study year: " + studentDTO.getStudyYear());
        }
        if (studentDTO.getStudyYear() != null && studentDTO.getAcademicDegree() != null) {
            if ((studentDTO.getStudyYear() <= 4 && !studentDTO.getAcademicDegree().equals(AcademicDegree.BACHELOR.toString())) ||
                    (studentDTO.getStudyYear() == 5 && !studentDTO.getAcademicDegree().equals(AcademicDegree.MASTER.toString()))) {
                throw new YearDoesNotMatchDegreeException("Study year does not match degree: study year: " +
                        studentDTO.getStudyYear() + ", degree: " + studentDTO.getAcademicDegree());
            }
        }
        if (studentDTO.getStudyYear() != null && studentDTO.getGroup() != null) {
            if (studentDTO.getStudyYear() != (studentDTO.getGroup() / 100) % 10) {
                throw new YearDoesNotMatchGroupException("Study year does not match group: study year: " +
                        studentDTO.getStudyYear() + ", group: " + studentDTO.getGroup());
            }
        }
    }

}
