// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : SellerController.java
//  Package : com.gnb.grameennaribazar.controller
//  Desc    : Seller এর সব pages handle করবে
//            Dashboard, Product, Order, Tracking
// ============================================================

package com.gnb.grameennaribazar.controller;

import com.gnb.grameennaribazar.model.*;
import com.gnb.grameennaribazar.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/seller")
public class SellerController {

    @Autowired
    private SellerService sellerService;

    // ── Dashboard ────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        Optional<Seller> sellerOpt = sellerService.findByUserId(userId);
        if (sellerOpt.isEmpty()) return "redirect:/login";

        Seller seller = sellerOpt.get();
        Integer sellerId = seller.getSellerId();

        // Dashboard data
        model.addAttribute("seller", seller);
        model.addAttribute("totalOrders", sellerService.getTotalOrders(sellerId));
        model.addAttribute("totalSales", sellerService.getTotalSales(sellerId));
        model.addAttribute("totalProducts",
                sellerService.getProductsBySeller(sellerId).size());
        model.addAttribute("recentOrders",
                sellerService.getOrdersBySeller(sellerId));

        return "seller-dashboard";
    }

    // ── Product Management ───────────────────────────────────

    // Products list দেখাও
    @GetMapping("/products")
    public String products(HttpSession session, Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        Optional<Seller> sellerOpt = sellerService.findByUserId(userId);
        if (sellerOpt.isEmpty()) return "redirect:/login";

        List<Product> products = sellerService
                .getProductsBySeller(sellerOpt.get().getSellerId());
        model.addAttribute("products", products);
        model.addAttribute("seller", sellerOpt.get());

        return "seller-products";
    }

    // Product add করো
    @PostMapping("/products/add")
    public String addProduct(HttpSession session,
                             @RequestParam String name,
                             @RequestParam String description,
                             @RequestParam String category,
                             @RequestParam BigDecimal price,
                             @RequestParam Integer stock,
                             @RequestParam(required = false) String imageUrl,
                             Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        Optional<Seller> sellerOpt = sellerService.findByUserId(userId);
        if (sellerOpt.isEmpty()) return "redirect:/login";

        sellerService.addProduct(
                sellerOpt.get().getSellerId(),
                name, description, category, price, stock, imageUrl
        );

        return "redirect:/seller/products";
    }

    // Product update করো
    @PostMapping("/products/update/{productId}")
    public String updateProduct(@PathVariable Integer productId,
                                @RequestParam String name,
                                @RequestParam String description,
                                @RequestParam String category,
                                @RequestParam BigDecimal price,
                                @RequestParam Integer stock,
                                @RequestParam(required = false) String imageUrl) {

        sellerService.updateProduct(
                productId, name, description, category, price, stock, imageUrl
        );
        return "redirect:/seller/products";
    }

    // Product delete করো
    @PostMapping("/products/delete/{productId}")
    public String deleteProduct(@PathVariable Integer productId) {
        sellerService.deleteProduct(productId);
        return "redirect:/seller/products";
    }

    // Stock update করো
    @PostMapping("/products/stock/{productId}")
    public String updateStock(@PathVariable Integer productId,
                              @RequestParam Integer stock) {
        sellerService.updateStock(productId, stock);
        return "redirect:/seller/products";
    }

    // ── Order Management ─────────────────────────────────────

    // Orders list দেখাও
    @GetMapping("/orders")
    public String orders(HttpSession session, Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        Optional<Seller> sellerOpt = sellerService.findByUserId(userId);
        if (sellerOpt.isEmpty()) return "redirect:/login";

        List<Order> orders = sellerService
                .getOrdersBySeller(sellerOpt.get().getSellerId());
        model.addAttribute("orders", orders);
        model.addAttribute("seller", sellerOpt.get());

        return "seller-orders";
    }

    // Order details দেখাও
    @GetMapping("/orders/{orderId}")
    public String orderDetails(@PathVariable Integer orderId,
                               HttpSession session,
                               Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        model.addAttribute("orderDetails",
                sellerService.getOrderDetails(orderId));
        model.addAttribute("latestTracking",
                sellerService.getLatestTracking(orderId));

        return "seller-orders";
    }

    // ── Delivery Tracking ────────────────────────────────────

    // Tracking page দেখাও
    @GetMapping("/tracking/{orderId}")
    public String tracking(@PathVariable Integer orderId,
                           HttpSession session,
                           Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        model.addAttribute("trackingHistory",
                sellerService.getTrackingHistory(orderId));
        model.addAttribute("latestTracking",
                sellerService.getLatestTracking(orderId));
        model.addAttribute("orderId", orderId);

        return "seller-tracking";
    }
}