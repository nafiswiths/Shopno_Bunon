// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : UserRepository.java
//  Package : com.gnb.grameennaribazar.repository
//  Desc    : User এর database operations
//            JpaRepository থেকে basic CRUD automatically পাবে
// ============================================================

package com.gnb.grameennaribazar.repository;

import com.gnb.grameennaribazar.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    // ── Email দিয়ে user খোঁজো — login এ কাজে লাগবে ─────────
    Optional<User> findByEmail(String email);

    // ── Email already exist করে কিনা check করো ──────────────
    boolean existsByEmail(String email);

    // ── Phone দিয়ে user খোঁজো ────────────────────────────────
    Optional<User> findByPhone(String phone);

    // ── Role দিয়ে সব user খোঁজো — admin panel এ কাজে লাগবে ──
    java.util.List<User> findByRole(User.Role role);
}