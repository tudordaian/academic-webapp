package com.example.moodle.grpc;

import com.example.moodle.services.ProfessorService;
import com.example.moodle.services.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import IdmService.IDMServiceProto.TokenResponse;
import java.io.IOException;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(JwtInterceptor.class);

    private final IdmServiceClient idmServiceClient;
    private final StudentService studentService;
    private final ProfessorService professorService;

    public JwtInterceptor(IdmServiceClient idmServiceClient,
                          StudentService studentService,
                          ProfessorService professorService) {
        this.idmServiceClient = idmServiceClient;
        this.studentService = studentService;
        this.professorService = professorService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) throws IOException {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: No token provided");
            return false;
        }

        // Extrag tokenul din header si il prevalidez
        token = token.substring(7);
        logger.info("Token: {}", token);
        TokenResponse tokenResponse = idmServiceClient.validateToken(token);
        if (!tokenResponse.getValid()) {
            logger.info("TokenResponse: {}", tokenResponse);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: Invalid token");
            return false;
        }
        if (tokenResponse.getExpired()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: Token expired");
            return false;
        }

        String role = tokenResponse.getRole();
        String username = tokenResponse.getSub();
        String requestURI = request.getRequestURI();

        // OPENAPI descriptor
        if (requestURI.matches("/v3/api-docs")) {
            return true;
        }

        logger.info("Role: {}, Username: {}, Request URI: {}", role, username, requestURI);

        return switch (role) {
            case "student" -> {
                Long studentId = studentService.findIdByEmail(username);
                String[] uriParts = requestURI.split("/");

                // GET student's disciplines
                if (requestURI.matches("/api/academicdb/students/\\d+/disciplines")) {
                    Long pathStudentId = Long.parseLong(uriParts[uriParts.length - 2]);
                    if (!pathStudentId.equals(studentId)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Student ID mismatch");
                        yield false;
                    }
                }
                // GET or UPDATE student by ID
                else if (requestURI.matches("/api/academicdb/students/\\d+")) {
                    Long pathStudentId = Long.parseLong(uriParts[uriParts.length - 1]);
                    if (!pathStudentId.equals(studentId)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Student ID mismatch");
                        yield false;
                    }
                }
                // GET student by EMAIL
                else if (requestURI.contains("/api/academicdb/students/user") && request.getParameter("username") != null) {
                    String queryUsername = request.getParameter("username");
                    if (!username.equals(queryUsername)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Username mismatch");
                        yield false;
                    }
                }
                // GET isEnrolled
                else if (requestURI.contains("/api/academicdb/students/isEnrolled")) {
                    yield true;
                }
                else {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    logger.warn("Forbidden: Invalid student request");
                    yield false;
                }

                yield true;
            }
            case "professor" -> {
                Long professorId = professorService.findIdByEmail(username);
                String[] uriParts = requestURI.split("/");
                // GET professor by ID
                if (requestURI.matches("/api/academicdb/professors/\\d+")) {
                    Long pathProfessorId = Long.parseLong(uriParts[uriParts.length - 1]);
                    if (!pathProfessorId.equals(professorId)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Professor ID mismatch");
                        yield false;
                    }
                }
                // GET professor by EMAIL
                else if (requestURI.contains("/api/academicdb/professors/user") && request.getParameter("username") != null) {
                    String queryUsername = request.getParameter("username");
                    if (!username.equals(queryUsername)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Username mismatch");
                        yield false;
                    }
                }
                // GET professor's disciplines
                else if (requestURI.matches("/api/academicdb/professors/\\d+/disciplines")) {
                    Long pathProfessorId = Long.parseLong(uriParts[uriParts.length - 2]);
                    if (!pathProfessorId.equals(professorId)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Professor ID mismatch");
                        yield false;
                    }
                }
                // GET professor's students for a discipline
                else if (requestURI.matches("/api/academicdb/professors/\\d+/disciplines/[^/]+/students")) {
                    Long pathProfessorId = Long.parseLong(uriParts[uriParts.length - 4]);
                    String disciplineCode = uriParts[uriParts.length - 2];
                    if (!pathProfessorId.equals(professorId) || !professorService.ownsDiscipline(professorId, disciplineCode)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Professor ID or discipline ownership mismatch");
                        yield false;
                    }
                }
                // UPDATE professor by ID
                else if (requestURI.matches("/api/academicdb/professors/\\d+")) {
                    Long pathProfessorId = Long.parseLong(uriParts[uriParts.length - 1]);
                    if (!pathProfessorId.equals(professorId)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Professor ID mismatch");
                        yield false;
                    }
                }
                // GET discipline by CODE
                else if (requestURI.matches("/api/academicdb/disciplines/[^/]+")) {
                    yield true;
                }
                // GET ALL disciplines
                else if (requestURI.matches("/api/academicdb/disciplines/all\\?page=\\d+&size=\\d+(&type=[^&]+)?(&category=[^&]+)?")) {
                    yield true;
                }
                // UPSERT of a discipline
                else if (requestURI.matches("/api/academicdb/disciplines/\\d+")) {
                    if ("PUT".equalsIgnoreCase(request.getMethod())) {
                        Long pathDisciplineId = Long.parseLong(uriParts[uriParts.length - 1]);
                        if (!pathDisciplineId.equals(professorId)) {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            logger.warn("Forbidden: You are not the owner of this discipline");
                            yield false;
                        }
                    }
                }
                // DELETE discipline
                else if (requestURI.matches("/api/academicdb/disciplines/[^/]+") && "DELETE".equalsIgnoreCase(request.getMethod())) {
                    String disciplineCode = uriParts[uriParts.length - 1];
                    if (!professorService.ownsDiscipline(professorId, disciplineCode)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: You are not the owner of this discipline");
                        yield false;
                    }
                }
                // GET isOwner
                else if (requestURI.contains("/api/academicdb/professors/isOwner")) {
                    yield true;
                }
                else {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    logger.warn("Forbidden: Invalid professor request");
                    yield false;
                }
                yield true;
            }
            case "admin" -> {
                // GET all students
                if (requestURI.matches("/api/academicdb/students/all") && "GET".equalsIgnoreCase(request.getMethod())) {
                    yield true;
                }
                // POST student
                if (requestURI.matches("/api/academicdb/students") && "POST".equalsIgnoreCase(request.getMethod())) {
                    yield true;
                }
                // DELETE student
                else if (requestURI.matches("/api/academicdb/students/\\d+") && "DELETE".equalsIgnoreCase(request.getMethod())) {
                    yield true;
                }
                // GET all professors
                if (requestURI.matches("/api/academicdb/professors/all") && "GET".equalsIgnoreCase(request.getMethod())) {
                    yield true;
                }
                // POST professor
                else if (requestURI.matches("/api/academicdb/professors") && "POST".equalsIgnoreCase(request.getMethod())) {
                    yield true;
                }
                // PUT professor
                else if (requestURI.matches("/api/academicdb/professors/\\d+") && "PUT".equalsIgnoreCase(request.getMethod())) {
                    yield true;
                }
                // DELETE professor
                else if (requestURI.matches("/api/academicdb/professors/\\d+") && "DELETE".equalsIgnoreCase(request.getMethod())) {
                    yield true;
                }
                else {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    logger.warn("Forbidden: Invalid admin request");
                    yield false;
                }
            }
            default -> {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                logger.warn("Forbidden: Invalid role");
                yield false;
            }
        };
    }
}