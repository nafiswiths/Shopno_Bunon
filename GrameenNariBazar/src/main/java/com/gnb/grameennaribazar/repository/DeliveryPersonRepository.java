// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : DeliveryPersonRepository.java
//  Package : com.gnb.grameennaribazar.repository
//  Desc    : Delivery Person এর database operations
//            Demo তে একটি account থাকবে
//            Buyer order করলে automatically এর কাছে যাবে
// ============================================================

package com.gnb.grameennaribazar.repository;

import com.gnb.grameennaribazar.model.DeliveryPerson;
import com.gnb.grameennaribazar.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeliveryPersonRepository extends JpaRepository<DeliveryPerson, Integer> {

    // ── User দিয়ে delivery person খোঁজো — login এর পর ───────
    Optional<DeliveryPerson> findByUser(User user);

    // ── User ID দিয়ে delivery person খোঁজো ───────────────────
    Optional<DeliveryPerson> findByUser_UserId(Integer userId);

    // ── প্রথম delivery person নাও — auto assign এ লাগবে ──────
    //    Demo তে একটিই account থাকবে
    Optional<DeliveryPerson> findFirstBy();
}