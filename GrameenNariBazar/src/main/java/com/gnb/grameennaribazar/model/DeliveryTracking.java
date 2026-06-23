// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : DeliveryTracking.java
//  Package : com.gnb.grameennaribazar.model
//  Desc    : Delivery Tracking এর data model
//            প্রতিটি status update এখানে log হবে
//            Buyer "Track Your Product" থেকে এটা দেখবে
//            Seller ও দেখতে পাবে delivery কোথায় আছে
// ============================================================

package com.gnb.grameennaribazar.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_tracking")
public class DeliveryTracking {

    // ── Primary Key ─────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_id")
    private Integer trackingId;

    // ── Order Reference ─────────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // ── Delivery Person Reference ────────────────────────────
    @ManyToOne
    @JoinColumn(name = "delivery_person_id", nullable = false)
    private DeliveryPerson deliveryPerson;

    // ── Tracking Status — ধাপে ধাপে update হবে ─────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TrackingStatus status;

    // ── Note — optional message ──────────────────────────────
    @Column(name = "note", length = 255)
    private String note;

    // ── Updated At — কখন status update হয়েছে ────────────────
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── Tracking Status Enum ─────────────────────────────────
    public enum TrackingStatus {
        assigned,       // Delivery person কে assign করা হয়েছে
        picked_up,      // Seller থেকে product নেওয়া হয়েছে
        on_the_way,     // রাস্তায় আছে
        nearby,         // কাছাকাছি পৌঁছেছে
        delivered       // পৌঁছে দেওয়া হয়েছে
    }

    // ── Auto set updatedAt before save ──────────────────────
    @PrePersist
    public void prePersist() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Getters & Setters ───────────────────────────────────
    public Integer getTrackingId()                      { return trackingId; }
    public void setTrackingId(Integer trackingId)       { this.trackingId = trackingId; }

    public Order getOrder()                             { return order; }
    public void setOrder(Order order)                   { this.order = order; }

    public DeliveryPerson getDeliveryPerson()                       { return deliveryPerson; }
    public void setDeliveryPerson(DeliveryPerson deliveryPerson)    { this.deliveryPerson = deliveryPerson; }

    public TrackingStatus getStatus()                   { return status; }
    public void setStatus(TrackingStatus status)        { this.status = status; }

    public String getNote()                             { return note; }
    public void setNote(String note)                    { this.note = note; }

    public LocalDateTime getUpdatedAt()                 { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)   { this.updatedAt = updatedAt; }
}