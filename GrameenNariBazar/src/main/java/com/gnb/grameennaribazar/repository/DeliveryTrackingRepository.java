// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : DeliveryTrackingRepository.java
//  Package : com.gnb.grameennaribazar.repository
//  Desc    : Delivery Tracking এর database operations
//            প্রতিটি status update এখানে log হবে
//            Buyer "Track Your Product" থেকে এটা দেখবে
//            Seller ও delivery কোথায় আছে দেখতে পাবে
// ============================================================

package com.gnb.grameennaribazar.repository;

import com.gnb.grameennaribazar.model.DeliveryPerson;
import com.gnb.grameennaribazar.model.DeliveryTracking;
import com.gnb.grameennaribazar.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryTrackingRepository extends JpaRepository<DeliveryTracking, Integer> {

    // ── Order এর সব tracking history — Track Your Product এ ──
    List<DeliveryTracking> findByOrderOrderByUpdatedAtAsc(Order order);

    // ── Order ID দিয়ে tracking history ───────────────────────
    List<DeliveryTracking> findByOrder_OrderIdOrderByUpdatedAtAsc(Integer orderId);

    // ── Order এর latest status — current status দেখাতে ───────
    Optional<DeliveryTracking> findFirstByOrderOrderByUpdatedAtDesc(Order order);

    // ── Order ID দিয়ে latest status ───────────────────────────
    Optional<DeliveryTracking> findFirstByOrder_OrderIdOrderByUpdatedAtDesc(
            Integer orderId
    );

    // ── Delivery person এর assigned orders ───────────────────
    List<DeliveryTracking> findByDeliveryPersonOrderByUpdatedAtDesc(
            DeliveryPerson deliveryPerson
    );

    // ── Status দিয়ে filter — delivery dashboard এ ────────────
    List<DeliveryTracking> findByStatus(DeliveryTracking.TrackingStatus status);
}