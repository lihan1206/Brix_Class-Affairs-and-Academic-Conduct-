package com.example.schoolsystem.interceptor;

import com.example.schoolsystem.entity.Role;
import com.example.schoolsystem.entity.User;
import com.example.schoolsystem.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        } else {
            token = request.getParameter("token");
        }
        
        if (token != null) {
            User user = userService.getUserByToken(token);
            if (user != null) {
                request.setAttribute("currentUser", user);
                
                String method = request.getMethod();
                String uri = request.getRequestURI();
                Role role = user.getRole();

                // 1. Student Restrictions
                if (role == Role.STUDENT) {
                    // Block System and Reports entirely
                    if (uri.startsWith("/api/system") || uri.startsWith("/api/reports")) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        return false;
                    }

                    // Global Block DELETE
                    if ("DELETE".equalsIgnoreCase(method)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        return false;
                    }

                    // Block Write Operations on Core/Management Resources
                    if (isManagementEndpoint(uri)) {
                        if (isWriteMethod(method)) {
                            // Exception: Submit Homework
                            if (uri.matches("/api/homework/\\d+/submit")) {
                                return true;
                            }
                            // Exception: Mark Transaction as Read
                            if (uri.matches("/api/transactions/\\d+/read")) {
                                return true;
                            }
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            return false;
                        }
                    }

                    // User Profile Protection
                    if (uri.startsWith("/api/users")) {
                        // Allow change password (usually POST /api/users/{id}/change-password)
                        if (uri.contains("/change-password")) {
                            if (!isOwnerRequest(uri, user.getId())) {
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                                return false;
                            }
                            return true;
                        }

                        // Allow updating own profile (PUT /api/users/{id})
                        if ("PUT".equalsIgnoreCase(method)) {
                            if (!isOwnerRequest(uri, user.getId())) {
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                                return false;
                            }
                            return true;
                        }

                        // Block creating new users
                        if ("POST".equalsIgnoreCase(method)) {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            return false;
                        }
                    }
                }
                
                // 2. Teacher Restrictions (Optional but good practice)
                if (role == Role.TEACHER) {
                    // Teachers shouldn't manage System Config or Delete Semesters/Global Users
                    if (uri.startsWith("/api/users") && "DELETE".equalsIgnoreCase(method)) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        return false;
                    }
                }

                return true;
            }
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }

    private boolean isManagementEndpoint(String uri) {
        return uri.startsWith("/api/classes") || 
               uri.startsWith("/api/courses") || 
               uri.startsWith("/api/semesters") || 
               uri.startsWith("/api/warning-rules") ||
               uri.startsWith("/api/homework") ||
               uri.startsWith("/api/transactions") ||
               uri.startsWith("/api/academic-warnings") ||
               uri.startsWith("/api/class-committees") ||
               uri.startsWith("/api/class-meetings") ||
               uri.startsWith("/api/attendance") ||
               uri.startsWith("/api/grades") ||
               uri.startsWith("/api/system");
    }

    private boolean isWriteMethod(String method) {
        return "POST".equalsIgnoreCase(method) || 
               "PUT".equalsIgnoreCase(method) || 
               "PATCH".equalsIgnoreCase(method) || 
               "DELETE".equalsIgnoreCase(method);
    }

    private boolean isOwnerRequest(String uri, Long userId) {
        // Extract ID from URI e.g. /api/users/123 or /api/users/123/change-password
        // Simple check: does URI contain /users/{userId}?
        // Note: This is a loose check. For strict security, parse the ID.
        // Assuming URI format /api/users/{id}...
        String prefix = "/api/users/" + userId;
        return uri.startsWith(prefix) && (uri.length() == prefix.length() || uri.charAt(prefix.length()) == '/');
    }
}
