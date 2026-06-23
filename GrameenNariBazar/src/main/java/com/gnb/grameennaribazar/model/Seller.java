// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : Seller.java
//  Package : com.gnb.grameennaribazar.model
//  Desc    : Seller এর data model
//            User register করার পর seller হলে এই table এ entry হবে
//            Admin approve করলে verification_status = approved হবে
// ============================================================

package com.gnb.grameennaribazar.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sellers")
public class Seller {

    // ── Primary Key ─────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "seller_id")
    private Integer sellerId;

    // ── User Reference ──────────────────────────────────────
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // ── Shop Info ───────────────────────────────────────────
    @Column(name = "shop_name", nullable = false, length = 150)
    private String shopName;

    @Column(name = "nid_number", length = 50)
    private String nidNumber;

    @Column(name = "shop_description", columnDefinition = "TEXT")
    private String shopDescription;

    // ── Verification — pending / approved / rejected ────────
    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    private VerificationStatus verificationStatus = VerificationStatus.pending;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // ── Status Enum ─────────────────────────────────────────
    public enum VerificationStatus {
        pending, approved, rejected
    }

    // ── Auto set createdAt before save ──────────────────────
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters & Setters ───────────────────────────────────
    public Integer getSellerId()                        { return sellerId; }
    public void setSellerId(Integer sellerId)           { this.sellerId = sellerId; }

    public User getUser()                               { return user; }
    public void setUser(User user)                      { this.user = user; }

    public String getShopName()                         { return shopName; }
    public void setShopName(String shopName)            { this.shopName = shopName; }

    public String getNidNumber()                        { return nidNumber; }
    public void setNidNumber(String nidNumber)          { this.nidNumber = nidNumber; }

    public String getShopDescription()                  { return shopDescription; }
    public void setShopDescription(String desc)         { this.shopDescription = desc; }

    public VerificationStatus getVerificationStatus()               { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus status)    { this.verificationStatus = status; }

    public LocalDateTime getCreatedAt()                     { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)       { this.createdAt = createdAt; }
}