// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : SellerService.java
//  Package : com.gnb.grameennaribazar.service
//  Desc    : Seller এর business logic
//            Product add/update/delete, stock manage
//            Order দেখা, Sales report, Delivery tracking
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
public class SellerService {

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private DeliveryTrackingRepository deliveryTrackingRepository;

    // ── Seller Info ──────────────────────────────────────────

    // User ID দিয়ে seller খোঁজো
    public Optional<Seller> findByUserId(Integer userId) {
        return sellerRepository.findByUser_UserId(userId);
    }

    // Seller ID দিয়ে seller খোঁজো
    public Optional<Seller> findById(Integer sellerId) {
        return sellerRepository.findById(sellerId);
    }

    // ── Product Management ───────────────────────────────────

    // Seller এর সব products দেখাও
    public List<Product> getProductsBySeller(Integer sellerId) {
        return productRepository.findBySeller_SellerId(sellerId);
    }

    // নতুন product add করো
    public Product addProduct(Integer sellerId, String name, String description,
                              String category, BigDecimal price,
                              Integer stock, String imageUrl) {

        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller পাওয়া যায়নি!"));

        Product product = new Product();
        product.setSeller(seller);
        product.setName(name);
        product.setDescription(description);
        product.setCategory(category);
        product.setPrice(price);
        product.setStock(stock);
        product.setImageUrl(imageUrl);
        product.setStatus(Product.ProductStatus.pending); // Admin approve করবে

        return productRepository.save(product);
    }

    // Product update করো
    public Product updateProduct(Integer productId, String name, String description,
                                 String category, BigDecimal price,
                                 Integer stock, String imageUrl) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product পাওয়া যায়নি!"));

        product.setName(name);
        product.setDescription(description);
        product.setCategory(category);
        product.setPrice(price);
        product.setStock(stock);
        product.setImageUrl(imageUrl);
        product.setStatus(Product.ProductStatus.pending); // আবার admin approve লাগবে

        return productRepository.save(product);
    }

    // Product delete করো
    public void deleteProduct(Integer productId) {
        productRepository.deleteById(productId);
    }

    // Stock update করো
    public Product updateStock(Integer productId, Integer stock) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product পাওয়া যায়নি!"));
        product.setStock(stock);
        return productRepository.save(product);
    }

    // ── Order Management ─────────────────────────────────────

    // Seller এর সব orders দেখাও
    public List<Order> getOrdersBySeller(Integer sellerId) {
        return orderRepository.findBySeller_SellerIdOrderByCreatedAtDesc(sellerId);
    }

    // Order এর details দেখাও
    public List<OrderDetail> getOrderDetails(Integer orderId) {
        return orderDetailRepository.findByOrder_OrderId(orderId);
    }

    // ── Delivery Tracking ────────────────────────────────────

    // Order এর current tracking status দেখাও
    public Optional<DeliveryTracking> getLatestTracking(Integer orderId) {
        return deliveryTrackingRepository
                .findFirstByOrder_OrderIdOrderByUpdatedAtDesc(orderId);
    }

    // Order এর সব tracking history দেখাও
    public List<DeliveryTracking> getTrackingHistory(Integer orderId) {
        return deliveryTrackingRepository
                .findByOrder_OrderIdOrderByUpdatedAtAsc(orderId);
    }

    // ── Sales Report ─────────────────────────────────────────

    // Seller এর total sales amount বের করো
    public BigDecimal getTotalSales(Integer sellerId) {
        List<Order> orders = orderRepository
                .findBySeller_SellerIdOrderByCreatedAtDesc(sellerId);

        return orders.stream()
                .filter(o -> o.getOrderStatus() == Order.OrderStatus.delivered)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Seller এর total order count
    public long getTotalOrders(Integer sellerId) {
        return orderRepository
                .findBySeller_SellerIdOrderByCreatedAtDesc(sellerId)
                .size();
    }
}