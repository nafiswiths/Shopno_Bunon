// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : Review.java
//  Package : com.gnb.grameennaribazar.model
//  Desc    : Review এর data model
//            Buyer product delivered হওয়ার পর
//            rating ও comment দিতে পারবে
//            একটি order এ একটি product এ একবারই review দেওয়া যাবে
// ============================================================

package com.gnb.grameennaribazar.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "reviews",
        uniqueConstraints = {
                // একই buyer একই product এ একই order এ একবারই review দিতে পারবে
                @UniqueConstraint(columnNames = {"buyer_id", "product_id", "order_id"})
        }
)
public class Review {

    // ── Primary Key ─────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private Integer reviewId;

    // ── Buyer Reference ─────────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    // ── Product Reference ───────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // ── Order Reference ─────────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // ── Rating — ১ থেকে ৫ ──────────────────────────────────
    @Column(name = "rating", nullable = false)
    private Integer rating;

    // ── Comment ─────────────────────────────────────────────
    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // ── Auto set createdAt before save ──────────────────────
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters & Setters ───────────────────────────────────
    public Integer getReviewId()                        { return reviewId; }
    public void setReviewId(Integer reviewId)           { this.reviewId = reviewId; }

    public User getBuyer()                              { return buyer; }
    public void setBuyer(User buyer)                    { this.buyer = buyer; }

    public Product getProduct()                         { return product; }
    public void setProduct(Product product)             { this.product = product; }

    public Order getOrder()                             { return order; }
    public void setOrder(Order order)                   { this.order = order; }

    public Integer getRating()                          { return rating; }
    public void setRating(Integer rating)               { this.rating = rating; }

    public String getComment()                          { return comment; }
    public void setComment(String comment)              { this.comment = comment; }

    public LocalDateTime getCreatedAt()                 { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)   { this.createdAt = createdAt; }
}