// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : Product.java
//  Package : com.gnb.grameennaribazar.model
//  Desc    : Product এর data model
//            Seller product add করবে, Admin approve করলে
//            status = approve d হবে, তখনই Buyer দেখতে পাবে
// ============================================================

package com.gnb.grameennaribazar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    // ── Primary Key ─────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Integer productId;

    // ── Seller Reference ────────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    // ── Product Info ─────────────────────────────────────────
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "stock", nullable = false)
    private Integer stock = 0;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    // ── Status — pending / approved / rejected ───────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ProductStatus status = ProductStatus.pending;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // ── Status Enum ──────────────────────────────────────────
    public enum ProductStatus {
        pending, approved, rejected
    }

    // ── Auto set createdAt before save ──────────────────────
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters & Setters ───────────────────────────────────
    public Integer getProductId()                       { return productId; }
    public void setProductId(Integer productId)         { this.productId = productId; }

    public Seller getSeller()                           { return seller; }
    public void setSeller(Seller seller)                { this.seller = seller; }

    public String getName()                             { return name; }
    public void setName(String name)                    { this.name = name; }

    public String getDescription()                      { return description; }
    public void setDescription(String description)      { this.description = description; }

    public String getCategory()                         { return category; }
    public void setCategory(String category)            { this.category = category; }

    public BigDecimal getPrice()                        { return price; }
    public void setPrice(BigDecimal price)              { this.price = price; }

    public Integer getStock()                           { return stock; }
    public void setStock(Integer stock)                 { this.stock = stock; }

    public String getImageUrl()                         { return imageUrl; }
    public void setImageUrl(String imageUrl)            { this.imageUrl = imageUrl; }

    public ProductStatus getStatus()                    { return status; }
    public void setStatus(ProductStatus status)         { this.status = status; }

    public LocalDateTime getCreatedAt()                 { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)   { this.createdAt = createdAt; }
}