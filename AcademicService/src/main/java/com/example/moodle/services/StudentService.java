package com.example.moodle.services;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.StudentDTO;
import com.example.moodle.entities.GenericMapper;
import com.example.moodle.entities.Student;
import com.example.moodle.enums.AcademicDegree;
import com.example.moodle.exceptions.DuplicateEmailException;
import com.example.moodle.repositories.StudentRepository;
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

    public List<StudentDTO> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(StudentDTO::new)
                .collect(Collectors.toList());
    }

    public Optional<StudentDTO> getStudentById(Long id) {
        return studentRepository.findById(id)
                .map(entity -> mapper.mapEntityToDto(entity, StudentDTO::new));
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
        if(studentRepository.existsByEmail(studentDTO.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + studentDTO.getEmail());
        }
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
        return studentRepository.findById(id).map(student -> {
            student.setFirstName(studentDTO.getFirstName());
            student.setLastName(studentDTO.getLastName());
            student.setEmail(studentDTO.getEmail());
            student.setAcademicDegree(AcademicDegree.valueOf(studentDTO.getAcademicDegree()));
            student.setStudyYear(studentDTO.getStudyYear());
            student.setGroup(studentDTO.getGroup());

            studentRepository.save(student);
            return new StudentDTO(student);
        });
    }

    public boolean deleteStudent(Long id) {
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }
}
