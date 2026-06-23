// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : BuyerService.java
//  Package : com.gnb.grameennaribazar.service
//  Desc    : Buyer এর business logic
//            Product browse, Cart, Order, Payment,
//            Tracking, Review, Complaint handle করবে
// ============================================================

package com.gnb.grameennaribazar.service;

import com.gnb.grameennaribazar.model.*;
import com.gnb.grameennaribazar.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BuyerService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private DeliveryTrackingRepository deliveryTrackingRepository;

    @Autowired
    private DeliveryPersonRepository deliveryPersonRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private UserRepository userRepository;

    // ── Product Browse ───────────────────────────────────────

    // সব approved shops দেখাও — FoodPanda style
    public List<Seller> getAllApprovedShops() {
        return sellerRepository.findByVerificationStatusOrderByShopNameAsc(
                Seller.VerificationStatus.approved
        );
    }

    // Shop search করো
    public List<Seller> searchShops(String keyword) {
        return sellerRepository.findByShopNameContainingIgnoreCase(keyword);
    }

    // একটি shop এর approved products দেখাও
    public List<Product> getProductsBySeller(Integer sellerId) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Shop পাওয়া যায়নি!"));
        return productRepository.findBySellerAndStatus(
                seller,
                Product.ProductStatus.approved
        );
    }

    // Category দিয়ে product filter করো
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByStatusAndCategory(
                Product.ProductStatus.approved, category
        );
    }

    // সব approved products দেখাও — category browse এ লাগবে
    public List<Product> getAllApprovedProducts() {
        return productRepository.findByStatus(Product.ProductStatus.approved);
    }

    // Keyword দিয়ে product search করো
    public List<Product> searchProducts(String keyword) {
        return productRepository.findByStatusAndNameContainingIgnoreCase(
                Product.ProductStatus.approved, keyword
        );
    }

    // Product details দেখাও
    public Optional<Product> getProductById(Integer productId) {
        return productRepository.findById(productId);
    }

    // ── Order ─────────────────────────────────────────────────

    // Order place করো — Admin approval লাগবে না
    public Order placeOrder(Integer buyerId, Integer sellerId,
                            String deliveryAddress,
                            List<Integer> productIds,
                            List<Integer> quantities) {

        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer পাওয়া যায়নি!"));

        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller পাওয়া যায়নি!"));

        // Order তৈরি করো
        Order order = new Order();
        order.setBuyer(buyer);
        order.setSeller(seller);
        order.setDeliveryAddress(deliveryAddress);
        order.setOrderStatus(Order.OrderStatus.placed);

        // Total amount calculate করো
        BigDecimal total = BigDecimal.ZERO;
        Order savedOrder = orderRepository.save(order);

        // Order details save করো
        for (int i = 0; i < productIds.size(); i++) {
            Product product = productRepository.findById(productIds.get(i))
                    .orElseThrow(() -> new RuntimeException("Product পাওয়া যায়নি!"));

            OrderDetail detail = new OrderDetail();
            detail.setOrder(savedOrder);
            detail.setProduct(product);
            detail.setQuantity(quantities.get(i));
            detail.setUnitPrice(product.getPrice());
            orderDetailRepository.save(detail);

            // Stock কমাও
            product.setStock(product.getStock() - quantities.get(i));
            productRepository.save(product);

            total = total.add(
                    product.getPrice().multiply(BigDecimal.valueOf(quantities.get(i)))
            );
        }

        // Total amount update করো
        savedOrder.setTotalAmount(total);
        orderRepository.save(savedOrder);

        // Automatically delivery person এ assign করো
        assignToDelivery(savedOrder);

        return savedOrder;
    }

    // Order automatically delivery person এ assign করো
    private void assignToDelivery(Order order) {
        deliveryPersonRepository.findFirstBy().ifPresent(deliveryPerson -> {
            DeliveryTracking tracking = new DeliveryTracking();
            tracking.setOrder(order);
            tracking.setDeliveryPerson(deliveryPerson);
            tracking.setStatus(DeliveryTracking.TrackingStatus.assigned);
            tracking.setNote("Order delivery তে assign হয়েছে");
            deliveryTrackingRepository.save(tracking);

            // Order status confirmed করো
            order.setOrderStatus(Order.OrderStatus.confirmed);
            orderRepository.save(order);
        });
    }

    // Buyer এর সব orders দেখাও
    public List<Order> getOrdersByBuyer(Integer buyerId) {
        return orderRepository.findByBuyer_UserIdOrderByCreatedAtDesc(buyerId);
    }

    // Order details দেখাও
    public List<OrderDetail> getOrderDetails(Integer orderId) {
        return orderDetailRepository.findByOrder_OrderId(orderId);
    }

    // ── Payment ───────────────────────────────────────────────

    // Payment save করো
    public Payment savePayment(Integer orderId,
                               Payment.PaymentMethod method) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order পাওয়া যায়নি!"));

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(method);

        // COD = pending, বাকি সব = paid (demo)
        if (method == Payment.PaymentMethod.cod) {
            payment.setPaymentStatus(Payment.PaymentStatus.pending);
        } else {
            payment.setPaymentStatus(Payment.PaymentStatus.paid);
            payment.setPaidAt(LocalDateTime.now());
        }

        payment.setSlipGenerated(true);
        return paymentRepository.save(payment);
    }

    // Payment দেখাও — slip generate এ লাগবে
    public Optional<Payment> getPaymentByOrderId(Integer orderId) {
        return paymentRepository.findByOrder_OrderId(orderId);
    }

    // ── Tracking ──────────────────────────────────────────────

    // Order এর সব tracking history দেখাও
    public List<DeliveryTracking> getTrackingHistory(Integer orderId) {
        return deliveryTrackingRepository
                .findByOrder_OrderIdOrderByUpdatedAtAsc(orderId);
    }

    // Order এর latest status দেখাও
    public Optional<DeliveryTracking> getLatestTracking(Integer orderId) {
        return deliveryTrackingRepository
                .findFirstByOrder_OrderIdOrderByUpdatedAtDesc(orderId);
    }

    // ── Review ────────────────────────────────────────────────

    // Review দাও
    public Review addReview(Integer buyerId, Integer productId,
                            Integer orderId, Integer rating, String comment) {

        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer পাওয়া যায়নি!"));

        // আগে review দিয়েছে কিনা check করো
        if (reviewRepository.existsByBuyerAndProduct_ProductIdAndOrder_OrderId(
                buyer, productId, orderId)) {
            throw new RuntimeException("এই product এ আগেই review দিয়েছেন!");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product পাওয়া যায়নি!"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order পাওয়া যায়নি!"));

        Review review = new Review();
        review.setBuyer(buyer);
        review.setProduct(product);
        review.setOrder(order);
        review.setRating(rating);
        review.setComment(comment);

        return reviewRepository.save(review);
    }

    // Product এর সব reviews দেখাও
    public List<Review> getReviewsByProduct(Integer productId) {
        return reviewRepository
                .findByProduct_ProductIdOrderByCreatedAtDesc(productId);
    }

    // ── Complaint ─────────────────────────────────────────────

    // Complaint করো
    public Complaint addComplaint(Integer buyerId, Integer orderId,
                                  Complaint.IssueType issueType,
                                  String description) {

        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer পাওয়া যায়নি!"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order পাওয়া যায়নি!"));

        Complaint complaint = new Complaint();
        complaint.setBuyer(buyer);
        complaint.setOrder(order);
        complaint.setIssueType(issueType);
        complaint.setDescription(description);
        complaint.setStatus(Complaint.ComplaintStatus.open);

        return complaintRepository.save(complaint);
    }

    // Buyer এর সব complaints দেখাও
    public List<Complaint> getComplaintsByBuyer(Integer buyerId) {
        // এটা দাও
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer পাওয়া যায়নি!"));
        return complaintRepository.findByBuyerOrderByCreatedAtDesc(buyer);
    }
}