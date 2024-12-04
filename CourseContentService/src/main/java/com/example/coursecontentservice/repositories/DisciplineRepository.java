package com.example.coursecontentservice.repositories;

import com.example.coursecontentservice.entities.Discipline;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DisciplineRepository extends MongoRepository<Discipline, String> {

    Discipline findByCode(String code);

    void deleteByCode(String code);

}
