package com.company.helpdesk.entity;

import java.time.LocalDateTime;

import com.company.helpdesk.enums.UserRole;

import jakarta.persistence.*;

@Entity                       // "this class is a database table"
@Table(name = "users")        // "user" is a reserved word in PostgreSQL
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // the database picks the id: 1, 2, 3...
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)   // stores "ADMIN" instead of a number like 2
    @Column(nullable = false)
    private UserRole role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist                    // runs automatically right before the first save
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Getters and setters: in VS Code, right-click → Source Action → Generate Getters and Setters
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}