package com.example.moodle.repositories;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.entities.Student;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findAll();

    boolean existsByEmail(String email);

    Optional<Student> findByEmail(String email);

    @Query("SELECT s.id FROM Student s WHERE s.email LIKE %:email%")
    Long findIdByEmail(@Param("email") String email);

    @Query("SELECT s.email FROM Student s WHERE s.id = :id")
    String findEmailById(@Param("id") Long id);

    @Query("SELECT new com.example.moodle.dto.DisciplineDTO(d) FROM Student s JOIN s.disciplines d WHERE s.id = :studentId")
    List<DisciplineDTO> findDisciplinesByStudentId(Long studentId);

    // Adaug asocierea in tabela student_discipline (ManyToMany) cand creez o disciplina noua
    @Modifying
    @Transactional
    @Query(value =
            "INSERT IGNORE INTO student_discipline (student_id, discipline_code) " +
            "SELECT s.id, :disciplineCode FROM student s " +
            "WHERE s.study_year = :studyYear", nativeQuery = true)
    void addStudentsToNewDiscipline(@Param("disciplineCode") String disciplineCode, @Param("studyYear") int studyYear);

    // Adaug asocierea in tabela student_discipline (ManyToMany) cand creez un student nou
    @Modifying
    @Transactional
    @Query(value =
            "INSERT INTO student_discipline (student_id, discipline_code) " +
            "SELECT :studentId, d.code FROM discipline d " +
            "WHERE d.study_year = :studyYear", nativeQuery = true)
    void addDisciplinesToNewStudent(@Param("studentId") Long studentId, @Param("studyYear") int studyYear);

    // Sterg asocierea din student_discipline inainte sa sterg DISCIPLINA insasi
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM student_discipline WHERE discipline_code = :disciplineCode", nativeQuery = true)
    void deleteAssociationsByDisciplineCode(@Param("disciplineCode") String disciplineCode);

    // Sterg asocierea din student_discipline inainte sa sterg STUDENTUL insasi
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM student_discipline WHERE student_id = :studentId", nativeQuery = true)
    void deleteAssociationsByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT CASE WHEN COUNT(sd) > 0 THEN true ELSE false END " +
            "FROM Student s JOIN s.disciplines sd " +
            "WHERE s.id = :studentId AND sd.code = :courseCode")
    boolean isStudentEnrolledInCourse(@Param("studentId") Long studentId, @Param("courseCode") String courseCode);
}
