package com.example.moodle.repositories;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.entities.Professor;
import com.example.moodle.enums.TeachingQualification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfessorRepository extends JpaRepository<Professor, Long> {
    List<Professor> findAll();

    boolean existsByEmail(String email);

    Optional<Professor> findByEmail(String email);

    @Query("SELECT p.id FROM Professor p WHERE p.email LIKE %:email%")
    Long findIdByEmail(@Param("email") String email);

    @Query("SELECT p FROM Professor p WHERE p.teachingQualification = :qualification")
    List<Professor> findByTeachingQualification(TeachingQualification qualification);

    @Query("SELECT p FROM Professor p WHERE LOWER(p.firstName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Professor> findByNameContainingIgnoreCase(String name);

    @Query("SELECT new com.example.moodle.dto.DisciplineDTO(d) FROM Professor p JOIN p.disciplines d WHERE p.id = :professorId")
    List<DisciplineDTO> findDisciplinesByProfessorId(Long professorId);
}
