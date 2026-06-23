// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : OrderDetail.java
//  Package : com.gnb.grameennaribazar.model
//  Desc    : Order Detail এর data model
//            একটি order এ অনেক product থাকতে পারে
//            Order ↔ Product এর মাঝের bridge table
// ============================================================

package com.gnb.grameennaribazar.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_details")
public class OrderDetail {

    // ── Primary Key ─────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_detail_id")
    private Integer orderDetailId;

    // ── Order Reference ─────────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // ── Product Reference ───────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // ── Quantity ────────────────────────────────────────────
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    // ── Unit Price — order করার সময়ের price save হবে ────────
    //    পরে product price change হলেও order এ আগের price থাকবে
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    // ── Getters & Setters ───────────────────────────────────
    public Integer getOrderDetailId()                       { return orderDetailId; }
    public void setOrderDetailId(Integer orderDetailId)     { this.orderDetailId = orderDetailId; }

    public Order getOrder()                                 { return order; }
    public void setOrder(Order order)                       { this.order = order; }

    public Product getProduct()                             { return product; }
    public void setProduct(Product product)                 { this.product = product; }

    public Integer getQuantity()                            { return quantity; }
    public void setQuantity(Integer quantity)               { this.quantity = quantity; }

    public BigDecimal getUnitPrice()                        { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice)          { this.unitPrice = unitPrice; }

    // ── Helper — total price for this line ──────────────────
    public BigDecimal getSubTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}