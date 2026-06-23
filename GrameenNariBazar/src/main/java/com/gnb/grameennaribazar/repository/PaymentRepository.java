// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : PaymentRepository.java
//  Package : com.gnb.grameennaribazar.repository
//  Desc    : Payment এর database operations
//            COD = pending, বাকি সব = paid (demo)
//            Payment slip generate হবে
// ============================================================

package com.gnb.grameennaribazar.repository;

import com.gnb.grameennaribazar.model.Order;
import com.gnb.grameennaribazar.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    // ── Order দিয়ে payment খোঁজো — slip generate এ লাগবে ────
    Optional<Payment> findByOrder(Order order);

    // ── Order ID দিয়ে payment খোঁজো ──────────────────────────
    Optional<Payment> findByOrder_OrderId(Integer orderId);

    // ── Payment method দিয়ে filter — admin report এ ──────────
    List<Payment> findByPaymentMethod(Payment.PaymentMethod paymentMethod);

    // ── Payment status দিয়ে filter ────────────────────────────
    //    pending = COD যেগুলো এখনো দেওয়া হয়নি
    List<Payment> findByPaymentStatus(Payment.PaymentStatus paymentStatus);

    // ── Slip generate হয়েছে কিনা check করো ───────────────────
    List<Payment> findBySlipGenerated(Boolean slipGenerated);
}