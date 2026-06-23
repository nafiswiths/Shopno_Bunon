// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : SellerRepository.java
//  Package : com.gnb.grameennaribazar.repository
//  Desc    : Seller এর database operations
//            Admin seller approve/reject করবে
//            Seller নিজের shop info দেখবে
// ============================================================

package com.gnb.grameennaribazar.repository;

import com.gnb.grameennaribazar.model.Seller;
import com.gnb.grameennaribazar.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SellerRepository extends JpaRepository<Seller, Integer> {

    // ── User দিয়ে seller খোঁজো — login এর পর seller info পেতে
    Optional<Seller> findByUser(User user);

    // ── User ID দিয়ে seller খোঁজো ────────────────────────────
    Optional<Seller> findByUser_UserId(Integer userId);

    // ── Verification status দিয়ে seller list পাও ─────────────
    //    Admin panel এ pending sellers দেখাবে
    List<Seller> findByVerificationStatus(Seller.VerificationStatus status);

    // ── Approved seller সব দেখাও — buyer এর shop list এ ──────
    List<Seller> findByVerificationStatusOrderByShopNameAsc(
            Seller.VerificationStatus status
    );

    // ── Shop name দিয়ে search করো ────────────────────────────
    List<Seller> findByShopNameContainingIgnoreCase(String shopName);
}