// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : Complaint.java
//  Package : com.gnb.grameennaribazar.model
//  Desc    : Complaint এর data model
//            Buyer complaint করতে পারবে
//            late delivery, wrong product, damaged product ইত্যাদি
//            Admin এটা handle করবে
// ============================================================

package com.gnb.grameennaribazar.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaints")
public class Complaint {

    // ── Primary Key ─────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "complaint_id")
    private Integer complaintId;

    // ── Buyer Reference ─────────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    // ── Order Reference ─────────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // ── Issue Type ──────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "issue_type", nullable = false)
    private IssueType issueType;

    // ── Description ─────────────────────────────────────────
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // ── Status — open / in_review / resolved ────────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ComplaintStatus status = ComplaintStatus.open;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // ── Issue Type Enum ─────────────────────────────────────
    public enum IssueType {
        late_delivery,      // দেরিতে delivery
        wrong_product,      // ভুল product
        damaged_product,    // নষ্ট product
        missing_item,       // product missing
        other               // অন্যান্য
    }

    // ── Complaint Status Enum ───────────────────────────────
    public enum ComplaintStatus {
        open,               // নতুন complaint
        in_review,          // Admin দেখছে
        resolved            // সমাধান হয়েছে
    }

    // ── Auto set createdAt before save ──────────────────────
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters & Setters ───────────────────────────────────
    public Integer getComplaintId()                         { return complaintId; }
    public void setComplaintId(Integer complaintId)         { this.complaintId = complaintId; }

    public User getBuyer()                                  { return buyer; }
    public void setBuyer(User buyer)                        { this.buyer = buyer; }

    public Order getOrder()                                 { return order; }
    public void setOrder(Order order)                       { this.order = order; }

    public IssueType getIssueType()                         { return issueType; }
    public void setIssueType(IssueType issueType)           { this.issueType = issueType; }

    public String getDescription()                          { return description; }
    public void setDescription(String description)          { this.description = description; }

    public ComplaintStatus getStatus()                      { return status; }
    public void setStatus(ComplaintStatus status)           { this.status = status; }

    public LocalDateTime getCreatedAt()                     { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)       { this.createdAt = createdAt; }
}