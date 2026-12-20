package org.lta.faultservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.lta.faultservice.entity.User;
import org.lta.faultservice.repository.UserRepository;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;

@Component
public class UserContextFilter extends OncePerRequestFilter {
    public static final String USER_HEADER = "X-User-Id";
    public static final String CURRENT_USER_ATTR = "CURRENT_USER";

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    public UserContextFilter(UserRepository userRepository, ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request){
        String path = request.getRequestURI();
        return HttpMethod.OPTIONS.matches(request.getMethod())
                || path.startsWith("/api/v1/lookup/")
                || !path.startsWith("/api/v1");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String userId = request.getHeader(USER_HEADER);
        if(userId == null || userId.isBlank()){
            writeUnauthorized(request, response, "Missing header :"+ USER_HEADER);
            return;
        }

        User user = userRepository.findById(userId.trim()).orElse(null);
        if(user == null){
            writeUnauthorized(request, response, "Unknown user id :"+ USER_HEADER);
            return;
        }

        request.setAttribute(CURRENT_USER_ATTR, user);
        filterChain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, message);
        problem.setTitle("Unauthorized");
        problem.setInstance(URI.create(request.getRequestURI()));

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), problem);
    }
}
