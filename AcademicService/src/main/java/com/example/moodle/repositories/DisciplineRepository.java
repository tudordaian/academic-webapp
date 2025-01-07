package com.example.moodle.repositories;

import com.example.moodle.dto.StudentDTO;
import com.example.moodle.entities.Discipline;
import com.example.moodle.enums.DisciplineCategory;
import com.example.moodle.enums.DisciplineType;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Repository
public interface DisciplineRepository extends JpaRepository<Discipline, Long> {

    List<Discipline> findAll();

    Optional<Discipline> findByCode(String code);

    boolean existsByCode(String disciplineCode);

    boolean existsByDisciplineOwnerIdAndCode(Long professorId, String code);

    @Query("SELECT d FROM Discipline d WHERE d.disciplineType = :type AND d.disciplineCategory = :category")
    Page<Discipline> findByDisciplineTypeAndDisciplineCategory(DisciplineType type, DisciplineCategory category, Pageable pageable);

    @Query("SELECT d FROM Discipline d WHERE d.disciplineType = :type")
    Page<Discipline> findByDisciplineType(DisciplineType type, Pageable pageable);

    @Query("SELECT d FROM Discipline d WHERE d.disciplineCategory = :category")
    Page<Discipline> findByDisciplineCategory(DisciplineCategory category, Pageable pageable);

    @Query("SELECT new com.example.moodle.dto.StudentDTO(s) FROM Discipline d JOIN d.students s WHERE d.code = :disciplineCode")
    List<StudentDTO> findStudentsByDisciplineCode(String disciplineCode);

}
