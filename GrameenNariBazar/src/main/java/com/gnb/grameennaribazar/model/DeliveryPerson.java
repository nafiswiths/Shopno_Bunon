// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : DeliveryPerson.java
//  Package : com.gnb.grameennaribazar.model
//  Desc    : Delivery Person এর data model
//            Admin এই account তৈরি করবে
//            Demo তে একটি account — Sundarban/Steadfast style
//            Buyer order করলে automatically এর কাছে যাবে
// ============================================================

package com.gnb.grameennaribazar.model;

import jakarta.persistence.*;

@Entity
@Table(name = "delivery_persons")
public class DeliveryPerson {

    // ── Primary Key ─────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_person_id")
    private Integer deliveryPersonId;

    // ── User Reference ──────────────────────────────────────
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // ── Area Coverage — কোন এলাকায় deliver করে ─────────────
    @Column(name = "area_coverage", length = 200)
    private String areaCoverage;

    // ── Total Deliveries — কতটা delivery সম্পন্ন হয়েছে ──────
    @Column(name = "total_deliveries")
    private Integer totalDeliveries = 0;

    // ── Getters & Setters ───────────────────────────────────
    public Integer getDeliveryPersonId()                        { return deliveryPersonId; }
    public void setDeliveryPersonId(Integer deliveryPersonId)   { this.deliveryPersonId = deliveryPersonId; }

    public User getUser()                                       { return user; }
    public void setUser(User user)                              { this.user = user; }

    public String getAreaCoverage()                             { return areaCoverage; }
    public void setAreaCoverage(String areaCoverage)            { this.areaCoverage = areaCoverage; }

    public Integer getTotalDeliveries()                         { return totalDeliveries; }
    public void setTotalDeliveries(Integer totalDeliveries)     { this.totalDeliveries = totalDeliveries; }
}