package com.example.moodle.repositories;

import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.entities.Professor;
import com.example.moodle.enums.TeachingQualification;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfessorRepository extends JpaRepository<Professor, Long> {
    Page<Professor> findAll(Pageable pageable);

    boolean existsByEmail(String email);

    Optional<Professor> findByEmail(String email);

    @Query("SELECT p.id FROM Professor p WHERE p.email LIKE %:email%")
    Long findIdByEmail(@Param("email") String email);

    @Query("SELECT p.email FROM Professor p WHERE p.id = :id")
    String findEmailById(@Param("id") Long id);

    @Query("SELECT p FROM Professor p WHERE p.teachingQualification = :qualification")
    Page<Professor> findByTeachingQualification(@Param("qualification") TeachingQualification qualification, Pageable pageable);

    @Query("SELECT p FROM Professor p WHERE LOWER(p.firstName) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Professor> findByNameContainingIgnoreCase(@Param("name") String name, Pageable pageable);

    @Query("SELECT p FROM Professor p WHERE p.teachingQualification = :qualification AND LOWER(p.firstName) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Professor> findByTeachingQualificationAndFirstNameContainingIgnoreCase(
            @Param("qualification") TeachingQualification qualification,
            @Param("name") String name,
            Pageable pageable);

    @Query("SELECT new com.example.moodle.dto.DisciplineDTO(d) FROM Professor p JOIN p.disciplines d WHERE p.id = :professorId")
    List<DisciplineDTO> findDisciplinesByProfessorId(@Param("professorId") Long professorId);
}
