package com.example.coursecontentservice.grpc;

import IdmService.IDMServiceProto.TokenResponse;
import com.example.coursecontentservice.services.DisciplineService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(JwtInterceptor.class);

    private final RestTemplate restTemplate;

    private final IdmServiceClient idmServiceClient;

    private final DisciplineService disciplineService;

    public JwtInterceptor(IdmServiceClient idmServiceClient,
                          RestTemplate restTemplate,
                          DisciplineService disciplineService) {
        this.idmServiceClient = idmServiceClient;
        this.restTemplate = restTemplate;
        this.disciplineService = disciplineService;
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
        TokenResponse tokenResponse = idmServiceClient.validateToken(token);
        if(!tokenResponse.getValid()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: Invalid token");
        }
        if(tokenResponse.getExpired()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: Token expired");
            return false;
        }

        String role = tokenResponse.getRole();
        String username = tokenResponse.getSub();
        String requestURI = request.getRequestURI();

        // Setez Authorization headerul cu tokenul jwt pentru requestul ce va fi trimis de restTemplate
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<String> httpEntity = new HttpEntity<>(headers);

        // OPENAPI descriptors
        if (requestURI.matches("/v3/api-docs") || requestURI.matches("/swagger-ui/index.html")) {
            return true;
        }

        logger.info("Role: {}, Username: {}, Request URI: {}", role, username, requestURI);

        return switch (role) {
            case "student" -> {
                String[] uriParts = requestURI.split("/");

                // GET discipline's contents
                if (requestURI.matches("/api/mongodb/disciplines")
                        && request.getQueryString() != null
                        && request.getQueryString().contains("code="))
                {
                    String disciplineCode = request.getParameter("code");

                    // Trimit un request sa verific daca studentul este inscris la discipiplina respectiva
                    String url = "http://academic-sql-service:8080/api/academicdb/students/isEnrolled?email=" + username + "&courseCode=" + disciplineCode;
                    ResponseEntity<Boolean> responseEntity = restTemplate.exchange(url, HttpMethod.GET, httpEntity, Boolean.class);
                    Boolean isEnrolled = responseEntity.getBody();
                    logger.info("Response from isEnrolled: {}", isEnrolled);

                    if (Boolean.FALSE.equals(isEnrolled)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Student not enrolled in course");
                        response.getWriter().write("Forbidden: Student not enrolled in course");
                        yield false;
                    }
                }
                // DOWNLOAD discipline's file
                else if (requestURI.matches("/api/mongodb/disciplines/file/[^/]+")
                        && "GET".equalsIgnoreCase(request.getMethod())
                        && request.getQueryString() != null
                        && request.getQueryString().contains("filename="))
                {
                    String disciplineCode = uriParts[uriParts.length - 1];

                    // Trimit un request sa verific daca studentul este inscris la discipiplina respectiva
                    String url = "http://academic-sql-service:8080/api/academicdb/students/isEnrolled?email=" + username + "&courseCode=" + disciplineCode;
                    ResponseEntity<Boolean> responseEntity = restTemplate.exchange(url, HttpMethod.GET, httpEntity, Boolean.class);
                    Boolean isEnrolled = responseEntity.getBody();
                    logger.info("Response from isEnrolled: {}", isEnrolled);

                    if (Boolean.FALSE.equals(isEnrolled)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Student not enrolled in course");
                        response.getWriter().write("Forbidden: Student not enrolled in course");
                        yield false;
                    }
                }
                else {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    logger.warn("Forbidden: Invalid student request");
                    yield false;
                }
                yield true;
            }
            case "professor" -> {
                String[] uriParts = requestURI.split("/");

                // GET discipline's contents
                if (requestURI.matches("/api/mongodb/disciplines")
                        && request.getQueryString() != null
                        && request.getQueryString().contains("code="))
                {
                    String disciplineCode = request.getParameter("code");

                    // Trimit un request sa verific daca profesorul este ownerul disciplinei respective
                    String url = "http://academic-sql-service:8080/api/academicdb/professors/isOwner?email=" + username + "&courseCode=" + disciplineCode;
                    ResponseEntity<Boolean> responseEntity = restTemplate.exchange(url, HttpMethod.GET, httpEntity, Boolean.class);
                    Boolean isOwner = responseEntity.getBody();
                    logger.info("Response from isOwner: {}", isOwner);

                    if (Boolean.FALSE.equals(isOwner)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Professor is not the owner of this course");
                        response.getWriter().write("Forbidden: Professor is not the owner of this course");
                        yield false;
                    }
                }
                // DOWNLOAD discipline's file
                else if (requestURI.matches("/api/mongodb/disciplines/file/[^/]+")
                        && request.getQueryString() != null
                        && request.getQueryString().contains("filename="))
                {
                    String disciplineCode = uriParts[uriParts.length - 1];

                    // Trimit un request sa verific daca profesorul este ownerul disciplinei respective
                    String url = "http://academic-sql-service:8080/api/academicdb/professors/isOwner?email=" + username + "&courseCode=" + disciplineCode;
                    ResponseEntity<Boolean> responseEntity = restTemplate.exchange(url, HttpMethod.GET, httpEntity, Boolean.class);
                    Boolean isOwner = responseEntity.getBody();
                    logger.info("Response from isOwner: {}", isOwner);

                    if (Boolean.FALSE.equals(isOwner)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Professor is not the owner of this course");
                        response.getWriter().write("Forbidden: Professor is not the owner of this course");
                        yield false;
                    }
                }
                // POST partial discipline
                else if (requestURI.matches("/api/mongodb/disciplines/createPartial")){
                    yield true;
                }
                // POST discipline contents
                else if (requestURI.matches("/api/mongodb/disciplines/[^/]+")
                        && ("POST".equalsIgnoreCase(request.getMethod()) || "PATCH".equalsIgnoreCase(request.getMethod()))) {
                    String disciplineCode = uriParts[uriParts.length - 1];

                    // Trimit un request sa verific daca profesorul este ownerul disciplinei respective
                    String url = "http://academic-sql-service:8080/api/academicdb/professors/isOwner?email=" + username + "&courseCode=" + disciplineCode;
                    ResponseEntity<Boolean> responseEntity = restTemplate.exchange(url, HttpMethod.GET, httpEntity, Boolean.class);
                    Boolean isOwner = responseEntity.getBody();
                    logger.info("Response from isOwner: {}", isOwner);

                    if (Boolean.FALSE.equals(isOwner)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Professor is not the owner of this course");
                        response.getWriter().write("Forbidden: Professor is not the owner of this course");
                        yield false;
                    }
                }
                // UPLOAD discipline's files
                else if (requestURI.matches("/api/mongodb/disciplines/upload/[^/]+") && "POST".equalsIgnoreCase(request.getMethod())) {
                    String disciplineCode = uriParts[uriParts.length - 1];

                    // Trimit un request sa verific daca profesorul este ownerul disciplinei respective
                    String url = "http://academic-sql-service:8080/api/academicdb/professors/isOwner?email=" + username + "&courseCode=" + disciplineCode;
                    ResponseEntity<Boolean> responseEntity = restTemplate.exchange(url, HttpMethod.GET, httpEntity, Boolean.class);
                    Boolean isOwner = responseEntity.getBody();
                    logger.info("Response from isOwner: {}", isOwner);

                    if (Boolean.FALSE.equals(isOwner)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Professor is not the owner of this course");
                        response.getWriter().write("Forbidden: Professor is not the owner of this course");
                        yield false;
                    }
                }
                // DELETE discipline's files
                else if (requestURI.matches("/api/mongodb/disciplines/deletefile/[^/]+") && "DELETE".equalsIgnoreCase(request.getMethod())) {
                    String disciplineCode = uriParts[uriParts.length - 1];

                    // Trimit un request sa verific daca profesorul este ownerul disciplinei respective
                    String url = "http://academic-sql-service:8080/api/academicdb/professors/isOwner?email=" + username + "&courseCode=" + disciplineCode;
                    ResponseEntity<Boolean> responseEntity = restTemplate.exchange(url, HttpMethod.GET, httpEntity, Boolean.class);
                    Boolean isOwner = responseEntity.getBody();
                    logger.info("Response from isOwner: {}", isOwner);

                    if (Boolean.FALSE.equals(isOwner)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Professor is not the owner of this course");
                        response.getWriter().write("Forbidden: Professor is not the owner of this course");
                        yield false;
                    }
                }
                // DELETE discipline's contents
                else if (requestURI.matches("/api/mongodb/disciplines/delete") && "DELETE".equalsIgnoreCase(request.getMethod())) {
                    String disciplineCode = request.getParameter("code");

                    // Verific daca exista disciplina intai
                    if (disciplineService.findByCode(disciplineCode) == null) {
                        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        response.getWriter().write("Not Found: Discipline does not exist");
                        yield false;
                    }

                    // Trimit un request sa verific daca profesorul este ownerul disciplinei respective
                    String url = "http://academic-sql-service:8080/api/academicdb/professors/isOwner?email=" + username + "&courseCode=" + disciplineCode;
                    ResponseEntity<Boolean> responseEntity = restTemplate.exchange(url, HttpMethod.GET, httpEntity, Boolean.class);
                    Boolean isOwner = responseEntity.getBody();
                    logger.info("Response from isOwner: {}", isOwner);

                    if (Boolean.FALSE.equals(isOwner)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        logger.warn("Forbidden: Professor is not the owner of this course");
                        response.getWriter().write("Forbidden: Professor is not the owner of this course");
                        yield false;
                    }
                }
                else {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    logger.warn("Forbidden: Invalid professor request");
                    yield false;
                }
                yield true;
            }
            default -> {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                logger.warn("Forbidden: Invalid role");
                yield false;
            }
        };
    }
}