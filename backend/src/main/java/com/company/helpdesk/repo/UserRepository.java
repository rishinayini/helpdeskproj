package com.company.helpdesk.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.company.helpdesk.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}
