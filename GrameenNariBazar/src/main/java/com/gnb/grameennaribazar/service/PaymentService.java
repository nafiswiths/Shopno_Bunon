// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : PaymentService.java
//  Package : com.gnb.grameennaribazar.service
//  Desc    : Payment এর business logic
//            COD = pending, বাকি সব = paid (demo)
//            Payment slip generate করা
//            Buyer ও Seller এর নাম slip এ থাকবে
// ============================================================

package com.gnb.grameennaribazar.service;

import com.gnb.grameennaribazar.model.*;
import com.gnb.grameennaribazar.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.math.BigDecimal;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;



    // ── Payment Save ─────────────────────────────────────────

    // Payment তৈরি করো
    public Payment createPayment(Integer orderId,
                                 Payment.PaymentMethod method) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order পাওয়া যায়নি!"));

        // আগে payment আছে কিনা check করো
        Optional<Payment> existing = paymentRepository
                .findByOrder_OrderId(orderId);
        if (existing.isPresent()) {
            return existing.get();
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(method);

        // COD = pending, বাকি সব = paid (demo — real integration নেই)
        if (method == Payment.PaymentMethod.cod) {
            payment.setPaymentStatus(Payment.PaymentStatus.pending);
        } else {
            payment.setPaymentStatus(Payment.PaymentStatus.paid);
            payment.setPaidAt(LocalDateTime.now());
        }

        payment.setSlipGenerated(true);
        return paymentRepository.save(payment);
    }

    // ── Payment Status Update ────────────────────────────────

    // COD delivered হলে payment paid করো
    public Payment markAsPaid(Integer orderId) {
        Payment payment = paymentRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment পাওয়া যায়নি!"));

        payment.setPaymentStatus(Payment.PaymentStatus.paid);
        payment.setPaidAt(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    // ── Payment Info ─────────────────────────────────────────

    // Order ID দিয়ে payment খোঁজো
    public Optional<Payment> getPaymentByOrderId(Integer orderId) {
        return paymentRepository.findByOrder_OrderId(orderId);
    }

    // Payment slip এর জন্য দরকারি সব info একসাথে
    public PaymentSlipInfo getSlipInfo(Integer orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order পাওয়া যায়নি!"));

        Payment payment = paymentRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment পাওয়া যায়নি!"));

        // Slip info object তৈরি করো
        PaymentSlipInfo info = new PaymentSlipInfo();
        info.setOrderId(orderId);
        info.setBuyerName(order.getBuyer().getName());
        info.setBuyerPhone(order.getBuyer().getPhone());
        info.setSellerName(order.getSeller().getShopName());
        info.setDeliveryAddress(order.getDeliveryAddress());
        info.setTotalAmount(order.getTotalAmount());
        info.setPaymentMethod(payment.getPaymentMethod().name().toUpperCase());
        info.setPaymentStatus(payment.getPaymentStatus().name().toUpperCase());
        info.setOrderDate(order.getCreatedAt());
        info.setPaidAt(payment.getPaidAt());

        return info;
    }

    // ── Payment Slip Info — inner class ──────────────────────
    //    Slip page এ এই data দেখাবে
    public static class PaymentSlipInfo {

        private Integer orderId;
        private String buyerName;
        private String buyerPhone;
        private String sellerName;
        private String deliveryAddress;
        private BigDecimal totalAmount;
        private String paymentMethod;
        private String paymentStatus;
        private LocalDateTime orderDate;
        private LocalDateTime paidAt;

        // Getters & Setters
        public Integer getOrderId()                         { return orderId; }
        public void setOrderId(Integer orderId)             { this.orderId = orderId; }

        public String getBuyerName()                        { return buyerName; }
        public void setBuyerName(String buyerName)          { this.buyerName = buyerName; }

        public String getBuyerPhone()                       { return buyerPhone; }
        public void setBuyerPhone(String buyerPhone)        { this.buyerPhone = buyerPhone; }

        public String getSellerName()                       { return sellerName; }
        public void setSellerName(String sellerName)        { this.sellerName = sellerName; }

        public String getDeliveryAddress()                          { return deliveryAddress; }
        public void setDeliveryAddress(String deliveryAddress)      { this.deliveryAddress = deliveryAddress; }

        public BigDecimal getTotalAmount()                        { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount)        { this.totalAmount = totalAmount; }

        public String getPaymentMethod()                            { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod)          { this.paymentMethod = paymentMethod; }

        public String getPaymentStatus()                            { return paymentStatus; }
        public void setPaymentStatus(String paymentStatus)          { this.paymentStatus = paymentStatus; }

        public LocalDateTime getOrderDate()                         { return orderDate; }
        public void setOrderDate(LocalDateTime orderDate)           { this.orderDate = orderDate; }

        public LocalDateTime getPaidAt()                            { return paidAt; }
        public void setPaidAt(LocalDateTime paidAt)                 { this.paidAt = paidAt; }
    }
}