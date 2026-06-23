// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : Payment.java
//  Package : com.gnb.grameennaribazar.model
//  Desc    : Payment এর data model
//            প্রতিটি order এর একটি payment record থাকবে
//            COD = pending, বাকি সব = paid (demo)
//            COD হলে payment slip generate হবে
// ============================================================

package com.gnb.grameennaribazar.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {

    // ── Primary Key ─────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Integer paymentId;

    // ── Order Reference — একটি order এ একটিই payment ────────
    @OneToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // ── Payment Method ──────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    // ── Payment Status ──────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus = PaymentStatus.pending;

    // ── Slip Generated — COD এ slip তৈরি হয়েছে কিনা ────────
    @Column(name = "slip_generated")
    private Boolean slipGenerated = false;

    // ── Paid At — payment হওয়ার সময় ────────────────────────
    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    // ── Payment Method Enum ─────────────────────────────────
    public enum PaymentMethod {
        cod,        // Cash on Delivery
        bkash,      // bKash
        nagad,      // Nagad
        card        // Card / Internet Banking
    }

    // ── Payment Status Enum ─────────────────────────────────
    public enum PaymentStatus {
        pending,    // COD — এখনো দেওয়া হয়নি
        paid        // Payment সম্পন্ন
    }

    // ── Getters & Setters ───────────────────────────────────
    public Integer getPaymentId()                       { return paymentId; }
    public void setPaymentId(Integer paymentId)         { this.paymentId = paymentId; }

    public Order getOrder()                             { return order; }
    public void setOrder(Order order)                   { this.order = order; }

    public PaymentMethod getPaymentMethod()                     { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod)   { this.paymentMethod = paymentMethod; }

    public PaymentStatus getPaymentStatus()                     { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus)   { this.paymentStatus = paymentStatus; }

    public Boolean getSlipGenerated()                       { return slipGenerated; }
    public void setSlipGenerated(Boolean slipGenerated)     { this.slipGenerated = slipGenerated; }

    public LocalDateTime getPaidAt()                    { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt)         { this.paidAt = paidAt; }
}