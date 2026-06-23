// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : OrderDetailRepository.java
//  Package : com.gnb.grameennaribazar.repository
//  Desc    : Order Detail এর database operations
//            একটি order এ কী কী product আছে সেটা এখান থেকে পাবো
//            Order summary ও payment slip এ কাজে লাগবে
// ============================================================

package com.gnb.grameennaribazar.repository;

import com.gnb.grameennaribazar.model.Order;
import com.gnb.grameennaribazar.model.OrderDetail;
import com.gnb.grameennaribazar.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Integer> {

    // ── Order এর সব details — order summary তে কাজে লাগবে ────
    List<OrderDetail> findByOrder(Order order);

    // ── Order ID দিয়ে details ─────────────────────────────────
    List<OrderDetail> findByOrder_OrderId(Integer orderId);

    // ── Product কতবার order হয়েছে — seller report এ ──────────
    List<OrderDetail> findByProduct(Product product);

    // ── Product ID দিয়ে order details ────────────────────────
    List<OrderDetail> findByProduct_ProductId(Integer productId);
}