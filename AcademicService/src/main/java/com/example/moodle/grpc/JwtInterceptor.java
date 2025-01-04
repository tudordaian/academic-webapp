package com.example.moodle.grpc;

import com.example.moodle.services.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import IdmService.IDMServiceProto.TokenResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final IdmServiceClient idmServiceClient;
    private final StudentService studentService;

    public JwtInterceptor(IdmServiceClient idmServiceClient,
                          StudentService studentService) {
        this.idmServiceClient = idmServiceClient;
        this.studentService = studentService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        token = token.substring(7);
        TokenResponse tokenResponse = idmServiceClient.validateToken(token);

        if (!tokenResponse.getValid() || tokenResponse.getExpired()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        String role = tokenResponse.getRole();
        String username = tokenResponse.getSub();
        request.setAttribute("role", role);
        String requestURI = request.getRequestURI();

        return switch (role) {
            case "student" -> handleStudentRole(requestURI, username, response);
            case "professor" -> handleProfessorRole(requestURI, response);
            case "admin" -> handleAdminRole(requestURI, response);
            default -> {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                yield false;
            }
        };
    }

    private boolean handleStudentRole(String requestURI, String username, HttpServletResponse response) {
        if (requestURI.matches("/api/academicdb/students/\\d+/disciplines")) {
            Long studentId = studentService.findIdByEmail(username);
            String[] uriParts = requestURI.split("/");
            Long pathStudentId = Long.parseLong(uriParts[uriParts.length - 2]);
            if (!pathStudentId.equals(studentId)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
        }
        if (requestURI.matches("/api/academicdb/students/\\d+")){
            Long studentId = studentService.findIdByEmail(username);
            String[] uriParts = requestURI.split("/");
            Long pathStudentId = Long.parseLong(uriParts[uriParts.length - 1]);
            if (!pathStudentId.equals(studentId)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
        }
        return true;
    }

    private boolean handleProfessorRole(String requestURI, HttpServletResponse response) {
        return true;
    }

    private boolean handleAdminRole(String requestURI, HttpServletResponse response) {
        return true;
    }
}
