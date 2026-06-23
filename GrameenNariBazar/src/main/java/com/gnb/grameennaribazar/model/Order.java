// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : Order.java
//  Package : com.gnb.grameennaribazar.model
//  Desc    : Order এর data model
//            Buyer direct order করবে — কোনো Admin approval নেই
//            order_status ধাপে ধাপে update হবে
// ============================================================

package com.gnb.grameennaribazar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    // ── Primary Key ─────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Integer orderId;

    // ── Buyer Reference ─────────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    // ── Seller Reference ────────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    // ── Delivery Address ────────────────────────────────────
    @Column(name = "delivery_address", nullable = false, columnDefinition = "TEXT")
    private String deliveryAddress;

    // ── Total Amount ────────────────────────────────────────
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    // ── Order Status — ধাপে ধাপে update হবে ────────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status")
    private OrderStatus orderStatus = OrderStatus.placed;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // ── Status Enum ─────────────────────────────────────────
    public enum OrderStatus {
        placed,         // Buyer order করেছে
        confirmed,      // System confirm করেছে
        packed,         // Seller pack করেছে
        picked_up,      // Delivery person নিয়েছে
        on_the_way,     // রাস্তায় আছে
        nearby,         // কাছাকাছি পৌঁছেছে
        delivered       // পৌঁছে দেওয়া হয়েছে
    }

    // ── Auto set createdAt before save ──────────────────────
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters & Setters ───────────────────────────────────
    public Integer getOrderId()                         { return orderId; }
    public void setOrderId(Integer orderId)             { this.orderId = orderId; }

    public User getBuyer()                              { return buyer; }
    public void setBuyer(User buyer)                    { this.buyer = buyer; }

    public Seller getSeller()                           { return seller; }
    public void setSeller(Seller seller)                { this.seller = seller; }

    public String getDeliveryAddress()                  { return deliveryAddress; }
    public void setDeliveryAddress(String address)      { this.deliveryAddress = address; }

    public BigDecimal getTotalAmount()                  { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount)  { this.totalAmount = totalAmount; }

    public OrderStatus getOrderStatus()                 { return orderStatus; }
    public void setOrderStatus(OrderStatus status)      { this.orderStatus = status; }

    public LocalDateTime getCreatedAt()                 { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)   { this.createdAt = createdAt; }
}