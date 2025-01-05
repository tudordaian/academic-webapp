package com.example.moodle.grpc;

import com.example.moodle.services.ProfessorService;
import com.example.moodle.services.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import IdmService.IDMServiceProto.TokenResponse;
import java.io.IOException;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final IdmServiceClient idmServiceClient;
    private final StudentService studentService;
    private final ProfessorService professorService;

    public JwtInterceptor(IdmServiceClient idmServiceClient,
                          StudentService studentService, ProfessorService professorService) {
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

        token = token.substring(7);
        TokenResponse tokenResponse = idmServiceClient.validateToken(token);

        if (!tokenResponse.getValid()) {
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
        request.setAttribute("role", role);
        String requestURI = request.getRequestURI();

        return switch (role) {
            case "student" -> {
                Long studentId = studentService.findIdByEmail(username);
                String[] uriParts = requestURI.split("/");
                // GET student's disciplines
                if (requestURI.matches("/api/academicdb/students/\\d+/disciplines")) {
                    Long pathStudentId = Long.parseLong(uriParts[uriParts.length - 2]);
                    if (!pathStudentId.equals(studentId)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        yield false;
                    }
                }
                // GET or UPDATE student by ID
                else if (requestURI.matches("/api/academicdb/students/\\d+")) {
                    Long pathStudentId = Long.parseLong(uriParts[uriParts.length - 1]);
                    if (!pathStudentId.equals(studentId)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        yield false;
                    }
                }
                // GET student by EMAIL
                else if (requestURI.contains("/api/academicdb/students/user") && request.getParameter("username") != null) {
                    String queryUsername = request.getParameter("username");
                    if (!username.equals(queryUsername)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        yield false;
                    }
                }
                else {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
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
                        yield false;
                    }
                }
                // GET professor by EMAIL
                else if (requestURI.contains("/api/academicdb/professors/user") && request.getParameter("username") != null) {
                    String queryUsername = request.getParameter("username");
                    if (!username.equals(queryUsername)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        yield false;
                    }
                }
                // GET professor's disciplines
                else if (requestURI.matches("/api/academicdb/professors/\\d+/disciplines")) {
                    Long pathProfessorId = Long.parseLong(uriParts[uriParts.length - 2]);
                    if (!pathProfessorId.equals(professorId)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        yield false;
                    }
                }
                // GET professor's students for a discipline
                else if (requestURI.matches("/api/academicdb/professors/\\d+/disciplines/[^/]+/students")) {
                    Long pathProfessorId = Long.parseLong(uriParts[uriParts.length - 4]);
                    String disciplineCode = uriParts[uriParts.length - 2];
                    if (!pathProfessorId.equals(professorId) || !professorService.ownsDiscipline(professorId, disciplineCode)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        yield false;
                    }
                }
                // UPDATE professor by ID
                else if (requestURI.matches("/api/academicdb/professors/\\d+")) {
                    Long pathProfessorId = Long.parseLong(uriParts[uriParts.length - 1]);
                    if (!pathProfessorId.equals(professorId)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        yield false;
                    }
                }
                else {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    yield false;
                }

                yield true;
            }
            default -> {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                yield false;
            }
        };
    }
}
