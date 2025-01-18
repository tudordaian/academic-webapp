package com.example.moodle.controllers;

import IdmService.IDMServiceProto;
import com.example.moodle.dto.DisciplineDTO;
import com.example.moodle.dto.ProfessorDTO;
import com.example.moodle.dto.StudentDTO;
import com.example.moodle.exceptions.DuplicateEmailException;
import com.example.moodle.exceptions.InvalidAssociationException;
import com.example.moodle.exceptions.InvalidTeachingQualificationException;
import com.example.moodle.grpc.IdmServiceClient;
import com.example.moodle.grpc.JwtInterceptor;
import com.example.moodle.services.DisciplineService;
import com.example.moodle.services.ProfessorService;
import com.example.moodle.utils.HateoasUtil;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/academicdb/professors")
@SecurityRequirement(name = "bearerAuth")
//@CrossOrigin(origins="http://localhost:3001")
public class ProfessorController {

    private static final Logger logger = LoggerFactory.getLogger(JwtInterceptor.class);

    private final ProfessorService professorService;

    private final DisciplineService disciplineService;

    private final IdmServiceClient idmServiceClient;

    public ProfessorController(ProfessorService professorService,
                               DisciplineService disciplineService,
                               IdmServiceClient idmServiceClient) {
        this.professorService = professorService;
        this.disciplineService = disciplineService;
        this.idmServiceClient = idmServiceClient;
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllProfessors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String qualification,
            @RequestParam(required = false) String first_name) {
        List<ProfessorDTO> professors;
        try {
            professors = professorService.getAllProfessors(page, size, qualification, first_name);
        } catch (InvalidTeachingQualificationException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Collections.singletonMap("error", e.getMessage()));
        }
        if (professors.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        List<EntityModel<ProfessorDTO>> resources = professors.stream()
                .map(HateoasUtil::toProfessorEntityModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/user")
    public ResponseEntity<EntityModel<ProfessorDTO>> getProfessorByUsername(@RequestParam String username) {
        return professorService.getProfessorByUsername(username)
                .map(HateoasUtil::toProfessorEntityModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<ProfessorDTO>> getProfessorById(@PathVariable Long id) {
        return professorService.getProfessorById(id)
                .map(HateoasUtil::toProfessorEntityModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/{id}/disciplines")
    public ResponseEntity<List<EntityModel<DisciplineDTO>>> getDisciplinesByProfessorId(@PathVariable Long id) {
        return professorService.getDisciplinesByProfessorId(id)
                .map(disciplines -> {
                    List<EntityModel<DisciplineDTO>> resources = disciplines.stream()
                            .map(HateoasUtil::toDisciplineEntityModelForProfessor)
                            .collect(Collectors.toList());
                    return ResponseEntity.ok(resources);
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("{id}/disciplines/{code}/students")
    public ResponseEntity<List<StudentDTO>> getStudentsByDisciplineCode(@PathVariable String code) {
        Optional<List<StudentDTO>> students = disciplineService.getStudentsByDisciplineCode(code);
        return students.map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping()
    public ResponseEntity<?> createProfessor(@RequestBody ProfessorDTO professorDTO) {
        // Inserez intai profesorul in serviciul IDM
        try {
            IDMServiceProto.InsertUserRequest insertUserRequest = IDMServiceProto.InsertUserRequest.newBuilder()
                    .setEmail(professorDTO.getEmail())
                    .setRole("professor")
                    .build();
            IDMServiceProto.InsertUserResponse insertUserResponse = idmServiceClient.insertUser(insertUserRequest);
            if (!insertUserResponse.getSuccess()) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to insert user in IDM service");
            }

            ProfessorDTO createdProfessor = professorService.createProfessor(professorDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProfessor);
        } catch (DuplicateEmailException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Collections.singletonMap("error", e.getMessage()));
        } catch (InvalidAssociationException | InvalidTeachingQualificationException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProfessor(
            @PathVariable Long id,
            @RequestBody ProfessorDTO professorDTO) {
        try {
            return professorService.updateProfessor(id, professorDTO)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (DuplicateEmailException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Collections.singletonMap("error", e.getMessage()));
        } catch (InvalidAssociationException | InvalidTeachingQualificationException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfessor(@PathVariable Long id) {
        String email = professorService.findEmailById(id);
        if (email == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        // Sterg intai user ul corespunzator din tabela users din serviciul IDM
        IDMServiceProto.DeleteUserRequest deleteUserRequest = IDMServiceProto.DeleteUserRequest.newBuilder()
                .setEmail(email)
                .build();
        IDMServiceProto.DeleteUserResponse deleteUserResponse = idmServiceClient.deleteUser(deleteUserRequest);

        if (!deleteUserResponse.getSuccess()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
        if (professorService.deleteProfessor(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/isOwner")
    public ResponseEntity<Boolean> isProfessorOwner(@RequestParam String email, @RequestParam String courseCode) {
        Long professorId = professorService.findIdByEmail(email);
        boolean isOwner = professorService.ownsDiscipline(professorId, courseCode);
        logger.info("Professor with email {} is owner of discipline {}: {}", email, courseCode, isOwner);
        return ResponseEntity.ok(isOwner);
    }
}
