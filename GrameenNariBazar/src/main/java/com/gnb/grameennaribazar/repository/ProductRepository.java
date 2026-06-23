// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : ProductRepository.java
//  Package : com.gnb.grameennaribazar.repository
//  Desc    : Product এর database operations
//            Seller product add/update/delete করবে
//            Buyer product browse ও search করবে
//            Admin product approve/reject করবে
// ============================================================

package com.gnb.grameennaribazar.repository;

import com.gnb.grameennaribazar.model.Product;
import com.gnb.grameennaribazar.model.Seller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // ── Seller এর সব product দেখাও — seller dashboard এ ──────
    List<Product> findBySeller(Seller seller);

    // ── Seller ID দিয়ে product দেখাও ─────────────────────────
    List<Product> findBySeller_SellerId(Integer sellerId);

    // ── Approved product সব দেখাও — buyer browse করবে ────────
    List<Product> findByStatus(Product.ProductStatus status);

    // ── Approved product category দিয়ে filter করো ────────────
    List<Product> findByStatusAndCategory(
            Product.ProductStatus status,
            String category
    );

    // ── Approved product name দিয়ে search করো ────────────────
    List<Product> findByStatusAndNameContainingIgnoreCase(
            Product.ProductStatus status,
            String name
    );

    // ── Seller এর pending products — admin approval এর জন্য ──
    List<Product> findBySellerAndStatus(
            Seller seller,
            Product.ProductStatus status
    );

    // ── Approved product seller দিয়ে দেখাও — shop page এ ─────
    List<Product> findBySellerAndStatus(
            Seller seller,
            Product.ProductStatus status,
            org.springframework.data.domain.Sort sort
    );
}