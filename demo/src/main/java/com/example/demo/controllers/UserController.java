package com.example.demo.controllers;

import com.example.demo.models.User;
import com.example.demo.security.JwtUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserController {

    @PersistenceContext
    private EntityManager entityManager;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @GetMapping("/users") // http://localhost:8080/api/v3/users?page=1
    public List<User> getUsers(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page) { // page starts at 1 now
        String currentUser = (String) request.getAttribute("user");
        System.out.println("Authenticated user: " + currentUser);

        int pageSize = 10;
        int offset = (page - 1) * pageSize;
        return entityManager.createQuery("SELECT u FROM User u", User.class)
                .setFirstResult(offset)
                .setMaxResults(pageSize)
                .getResultList();
    }

    @PostMapping("/signup")
    @Transactional
    public User postMethodName(@RequestBody User user) {
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);

        entityManager.persist(user);
        return user;
    }

    @PostMapping("/signin")
    public LoginResponse login(@RequestBody LoginRequest loginRequest) {
        // Find user by email
        List<User> users = entityManager.createQuery(
                "SELECT u FROM User u WHERE u.email = :email", User.class)
                .setParameter("email", loginRequest.getEmail())
                .getResultList();

        if (users.isEmpty()) {
            throw new RuntimeException("Invalid credentials");
        }

        User user = users.get(0);

        // Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        // Generate JWT token
        String token = JwtUtil.generateToken(user.getEmail());
        return new LoginResponse(token);
    }

    public static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class LoginResponse {
        private String token;

        public LoginResponse(String token) {
            this.token = token;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }
    }

}
