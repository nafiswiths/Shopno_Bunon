// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : OrderRepository.java
//  Package : com.gnb.grameennaribazar.repository
//  Desc    : Order এর database operations
//            Buyer order করবে — Admin approval নেই
//            Seller নিজের orders দেখবে
//            Admin সব orders monitor করবে
// ============================================================

package com.gnb.grameennaribazar.repository;

import com.gnb.grameennaribazar.model.Order;
import com.gnb.grameennaribazar.model.Seller;
import com.gnb.grameennaribazar.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    // ── Buyer এর সব orders — buyer dashboard এ ───────────────
    List<Order> findByBuyerOrderByCreatedAtDesc(User buyer);

    // ── Buyer ID দিয়ে orders ──────────────────────────────────
    List<Order> findByBuyer_UserIdOrderByCreatedAtDesc(Integer buyerId);

    // ── Seller এর সব orders — seller dashboard এ ─────────────
    List<Order> findBySellerOrderByCreatedAtDesc(Seller seller);

    // ── Seller ID দিয়ে orders ─────────────────────────────────
    List<Order> findBySeller_SellerIdOrderByCreatedAtDesc(Integer sellerId);

    // ── Order status দিয়ে filter — admin panel এ ─────────────
    List<Order> findByOrderStatusOrderByCreatedAtDesc(Order.OrderStatus orderStatus);

    // ── Seller এর নির্দিষ্ট status এর orders ─────────────────
    List<Order> findBySellerAndOrderStatus(
            Seller seller,
            Order.OrderStatus orderStatus
    );
}