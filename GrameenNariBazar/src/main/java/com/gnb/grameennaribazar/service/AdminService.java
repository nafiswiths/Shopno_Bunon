// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : AdminService.java
//  Package : com.gnb.grameennaribazar.service
//  Desc    : Admin এর business logic
//            Seller approve/reject, Product approve/reject
//            Complaint handle, Report দেখা
// ============================================================

package com.gnb.grameennaribazar.service;

import com.gnb.grameennaribazar.model.*;
import com.gnb.grameennaribazar.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private DeliveryPersonRepository deliveryPersonRepository;

    // ── Seller Management ────────────────────────────────────

    // সব pending sellers দেখাও
    public List<Seller> getPendingSellers() {
        return sellerRepository.findByVerificationStatus(
                Seller.VerificationStatus.pending
        );
    }

    // সব approved sellers দেখাও
    public List<Seller> getApprovedSellers() {
        return sellerRepository.findByVerificationStatus(
                Seller.VerificationStatus.approved
        );
    }

    // সব sellers দেখাও
    public List<Seller> getAllSellers() {
        return sellerRepository.findAll();
    }

    // Seller approve করো
    public Seller approveSeller(Integer sellerId) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller পাওয়া যায়নি!"));
        seller.setVerificationStatus(Seller.VerificationStatus.approved);
        return sellerRepository.save(seller);
    }

    // Seller reject করো
    public Seller rejectSeller(Integer sellerId) {
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller পাওয়া যায়নি!"));
        seller.setVerificationStatus(Seller.VerificationStatus.rejected);
        return sellerRepository.save(seller);
    }

    // ── Product Management ───────────────────────────────────

    // সব pending products দেখাও
    public List<Product> getPendingProducts() {
        return productRepository.findByStatus(Product.ProductStatus.pending);
    }

    // সব approved products দেখাও
    public List<Product> getApprovedProducts() {
        return productRepository.findByStatus(Product.ProductStatus.approved);
    }

    // সব products দেখাও
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Product approve করো
    public Product approveProduct(Integer productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product পাওয়া যায়নি!"));
        product.setStatus(Product.ProductStatus.approved);
        return productRepository.save(product);
    }

    // Product reject করো
    public Product rejectProduct(Integer productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product পাওয়া যায়নি!"));
        product.setStatus(Product.ProductStatus.rejected);
        return productRepository.save(product);
    }

    // ── Order Management ─────────────────────────────────────

    // সব orders দেখাও
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Status দিয়ে orders filter করো
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByOrderStatusOrderByCreatedAtDesc(status);
    }

    // ── Complaint Management ─────────────────────────────────

    // সব open complaints দেখাও
    public List<Complaint> getOpenComplaints() {
        return complaintRepository.findByStatusOrderByCreatedAtDesc(
                Complaint.ComplaintStatus.open
        );
    }

    // সব complaints দেখাও
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    // Complaint in_review করো
    public Complaint reviewComplaint(Integer complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint পাওয়া যায়নি!"));
        complaint.setStatus(Complaint.ComplaintStatus.in_review);
        return complaintRepository.save(complaint);
    }

    // Complaint resolve করো
    public Complaint resolveComplaint(Integer complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint পাওয়া যায়নি!"));
        complaint.setStatus(Complaint.ComplaintStatus.resolved);
        return complaintRepository.save(complaint);
    }

    // ── Dashboard Report ─────────────────────────────────────

    // Total users count
    public long getTotalUsers() {
        return userRepository.count();
    }

    // Total sellers count
    public long getTotalSellers() {
        return sellerRepository.count();
    }

    // Total products count
    public long getTotalProducts() {
        return productRepository.count();
    }

    // Total orders count
    public long getTotalOrders() {
        return orderRepository.count();
    }

    // Total revenue
    public BigDecimal getTotalRevenue() {
        return orderRepository
                .findByOrderStatusOrderByCreatedAtDesc(Order.OrderStatus.delivered)
                .stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Total open complaints count
    public long getOpenComplaintsCount() {
        return complaintRepository
                .findByStatusOrderByCreatedAtDesc(Complaint.ComplaintStatus.open)
                .size();
    }

    // Pending sellers count
    public long getPendingSellersCount() {
        return sellerRepository
                .findByVerificationStatus(Seller.VerificationStatus.pending)
                .size();
    }

    // Pending products count
    public long getPendingProductsCount() {
        return productRepository
                .findByStatus(Product.ProductStatus.pending)
                .size();
    }

    // ── Delivery Person Management ───────────────────────────

    // Delivery person তৈরি করো
    public DeliveryPerson createDeliveryPerson(Integer userId,
                                               String areaCoverage) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User পাওয়া যায়নি!"));

        DeliveryPerson dp = new DeliveryPerson();
        dp.setUser(user);
        dp.setAreaCoverage(areaCoverage);
        dp.setTotalDeliveries(0);

        return deliveryPersonRepository.save(dp);
    }

    // সব delivery persons দেখাও
    public List<DeliveryPerson> getAllDeliveryPersons() {
        return deliveryPersonRepository.findAll();
    }

    // Seller find by ID
    public Optional<Seller> findSellerById(Integer sellerId) {
        return sellerRepository.findById(sellerId);
    }

    // Product find by ID
    public Optional<Product> findProductById(Integer productId) {
        return productRepository.findById(productId);
    }
}