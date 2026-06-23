// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : ReviewRepository.java
//  Package : com.gnb.grameennaribazar.repository
//  Desc    : Review এর database operations
//            Buyer delivered order এ review দিতে পারবে
//            Product page এ reviews দেখাবে
// ============================================================

package com.gnb.grameennaribazar.repository;

import com.gnb.grameennaribazar.model.Product;
import com.gnb.grameennaribazar.model.Review;
import com.gnb.grameennaribazar.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    // ── Product এর সব reviews — product page এ দেখাবে ────────
    List<Review> findByProductOrderByCreatedAtDesc(Product product);

    // ── Product ID দিয়ে reviews ───────────────────────────────
    List<Review> findByProduct_ProductIdOrderByCreatedAtDesc(Integer productId);

    // ── Buyer এর সব reviews ───────────────────────────────────
    List<Review> findByBuyer(User buyer);

    // ── Buyer এই product এ review দিয়েছে কিনা check করো ──────
    boolean existsByBuyerAndProduct_ProductIdAndOrder_OrderId(
            User buyer,
            Integer productId,
            Integer orderId
    );

    // ── Product এর average rating বের করো ────────────────────
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.productId = :productId")
    Double findAverageRatingByProductId(Integer productId);

    // ── Buyer ও Order দিয়ে review খোঁজো ──────────────────────
    Optional<Review> findByBuyerAndOrder_OrderId(User buyer, Integer orderId);
}