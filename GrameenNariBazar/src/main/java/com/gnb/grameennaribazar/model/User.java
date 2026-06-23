// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : User.java
//  Package : com.gnb.model
//  Desc    : সব ধরনের user এর data model
//            role দিয়ে seller/buyer/admin/delivery আলাদা হবে
// ============================================================

package com.gnb.grameennaribazar.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    // ── Primary Key ─────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    // ── Basic Info ──────────────────────────────────────────
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    // ── Role — seller / buyer / admin / delivery ────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // ── Role Enum ───────────────────────────────────────────
    public enum Role {
        seller, buyer, admin, delivery
    }

    // ── Auto set createdAt before save ──────────────────────
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters & Setters ───────────────────────────────────
    public Integer getUserId()                  { return userId; }
    public void setUserId(Integer userId)       { this.userId = userId; }

    public String getName()                     { return name; }
    public void setName(String name)            { this.name = name; }

    public String getEmail()                    { return email; }
    public void setEmail(String email)          { this.email = email; }

    public String getPassword()                 { return password; }
    public void setPassword(String password)    { this.password = password; }

    public String getPhone()                    { return phone; }
    public void setPhone(String phone)          { this.phone = phone; }

    public String getAddress()                  { return address; }
    public void setAddress(String address)      { this.address = address; }

    public Role getRole()                       { return role; }
    public void setRole(Role role)              { this.role = role; }

    public LocalDateTime getCreatedAt()                     { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)       { this.createdAt = createdAt; }
}