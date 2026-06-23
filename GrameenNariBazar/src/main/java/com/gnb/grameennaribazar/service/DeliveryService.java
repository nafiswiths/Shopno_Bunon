// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : DeliveryService.java
//  Package : com.gnb.grameennaribazar.service
//  Desc    : Delivery Person এর business logic
//            Assigned orders দেখা
//            Status update করা
//            Delivery history দেখা
// ============================================================

package com.gnb.grameennaribazar.service;

import com.gnb.grameennaribazar.model.*;
import com.gnb.grameennaribazar.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DeliveryService {

    @Autowired
    private DeliveryPersonRepository deliveryPersonRepository;

    @Autowired
    private DeliveryTrackingRepository deliveryTrackingRepository;

    @Autowired
    private OrderRepository orderRepository;

    // ── Delivery Person Info ─────────────────────────────────

    // User ID দিয়ে delivery person খোঁজো
    public Optional<DeliveryPerson> findByUserId(Integer userId) {
        return deliveryPersonRepository.findByUser_UserId(userId);
    }

    // ── Order Management ─────────────────────────────────────

    // Delivery person এর সব assigned orders দেখাও
    public List<DeliveryTracking> getAssignedOrders(Integer deliveryPersonId) {
        DeliveryPerson dp = deliveryPersonRepository.findById(deliveryPersonId)
                .orElseThrow(() -> new RuntimeException("Delivery person পাওয়া যায়নি!"));
        return deliveryTrackingRepository
                .findByDeliveryPersonOrderByUpdatedAtDesc(dp);
    }

    // Order এর সব tracking history দেখাও
    public List<DeliveryTracking> getTrackingHistory(Integer orderId) {
        return deliveryTrackingRepository
                .findByOrder_OrderIdOrderByUpdatedAtAsc(orderId);
    }

    // Order এর latest status দেখাও
    public Optional<DeliveryTracking> getLatestStatus(Integer orderId) {
        return deliveryTrackingRepository
                .findFirstByOrder_OrderIdOrderByUpdatedAtDesc(orderId);
    }

    // ── Status Update ────────────────────────────────────────

    // Delivery status update করো
    public DeliveryTracking updateStatus(Integer orderId,
                                         Integer deliveryPersonId,
                                         DeliveryTracking.TrackingStatus status,
                                         String note) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order পাওয়া যায়নি!"));

        DeliveryPerson dp = deliveryPersonRepository.findById(deliveryPersonId)
                .orElseThrow(() -> new RuntimeException("Delivery person পাওয়া যায়নি!"));

        // নতুন tracking entry তৈরি করো
        DeliveryTracking tracking = new DeliveryTracking();
        tracking.setOrder(order);
        tracking.setDeliveryPerson(dp);
        tracking.setStatus(status);
        tracking.setNote(note);
        deliveryTrackingRepository.save(tracking);

        // Order status ও update করো
        Order.OrderStatus orderStatus = switch (status) {
            case picked_up  -> Order.OrderStatus.picked_up;
            case on_the_way -> Order.OrderStatus.on_the_way;
            case nearby     -> Order.OrderStatus.nearby;
            case delivered  -> Order.OrderStatus.delivered;
            default         -> order.getOrderStatus();
        };

        order.setOrderStatus(orderStatus);
        orderRepository.save(order);

        // Delivered হলে total deliveries count বাড়াও
        if (status == DeliveryTracking.TrackingStatus.delivered) {
            dp.setTotalDeliveries(dp.getTotalDeliveries() + 1);
            deliveryPersonRepository.save(dp);
        }

        return tracking;
    }

    // ── Delivery History ─────────────────────────────────────

    // Delivery person এর completed deliveries
    public List<DeliveryTracking> getCompletedDeliveries(Integer deliveryPersonId) {
        return deliveryTrackingRepository
                .findByStatus(DeliveryTracking.TrackingStatus.delivered);
    }
}