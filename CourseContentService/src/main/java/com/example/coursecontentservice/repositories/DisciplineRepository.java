package com.example.coursecontentservice.repositories;

import com.example.coursecontentservice.entities.Discipline;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface DisciplineRepository extends MongoRepository<Discipline, String> {

    Optional<Discipline> findByCode(String code);

    void deleteByCode(String code);

}
