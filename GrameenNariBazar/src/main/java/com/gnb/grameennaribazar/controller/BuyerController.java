// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : BuyerController.java
//  Package : com.gnb.grameennaribazar.controller
//  Desc    : Buyer এর সব pages handle করবে
//            Shop browse, Cart, Order, Payment, Tracking,
//            Review, Complaint
// ============================================================

package com.gnb.grameennaribazar.controller;

import com.gnb.grameennaribazar.model.*;
import com.gnb.grameennaribazar.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.math.BigDecimal;

@Controller
@RequestMapping("/buyer")
public class BuyerController {

    @Autowired
    private BuyerService buyerService;

    @Autowired
    private PaymentService paymentService;

    // ── Dashboard — FoodPanda style shop list ────────────────

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session,
                            Model model,
                            @RequestParam(required = false) String search) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        // Search আছে কিনা দেখো
        List<Seller> shops;
        if (search != null && !search.isEmpty()) {
            shops = buyerService.searchShops(search);
            model.addAttribute("search", search);
        } else {
            shops = buyerService.getAllApprovedShops();
        }

        model.addAttribute("shops", shops);
        return "buyer-dashboard";
    }

    // ── Shop Page — একটা shop এর সব products ────────────────

    @GetMapping("/shop/{sellerId}")
    public String shopPage(@PathVariable Integer sellerId,
                           @RequestParam(required = false) String category,
                           HttpSession session,
                           Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<Product> products;
        if (category != null && !category.isEmpty()) {
            products = buyerService.getProductsByCategory(category);
        } else {
            products = buyerService.getProductsBySeller(sellerId);
        }

        model.addAttribute("products", products);
        model.addAttribute("sellerId", sellerId);
        model.addAttribute("category", category);

        return "buyer-shop";
    }

    // ── Browse All Products by Category ─────────────────────

    @GetMapping("/products")
    public String browseProducts(@RequestParam(required = false) String category,
                                 @RequestParam(required = false) String search,
                                 HttpSession session,
                                 Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<Product> products;
        if (category != null && !category.isEmpty()) {
            products = buyerService.getProductsByCategory(category);
            model.addAttribute("pageTitle", category);
        } else if (search != null && !search.isEmpty()) {
            products = buyerService.searchProducts(search);
            model.addAttribute("pageTitle", "Search: " + search);
        } else {
            // Show all approved products
            products = buyerService.getAllApprovedProducts();
            model.addAttribute("pageTitle", "All Products");
        }

        model.addAttribute("products", products);
        model.addAttribute("category", category);
        model.addAttribute("sellerId", null);

        return "buyer-shop";
    }

    // ── Cart ─────────────────────────────────────────────────

    // Cart page দেখাও
    @GetMapping("/cart")
    public String cartPage(HttpSession session, Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        // Cart session থেকে নাও
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> cart =
                (Map<Integer, Integer>) session.getAttribute("cart");

        if (cart == null) cart = new HashMap<>();

        // Cart items details বের করো
        List<Map<String, Object>> cartItems = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            buyerService.getProductById(entry.getKey()).ifPresent(product -> {
                Map<String, Object> item = new HashMap<>();
                item.put("product", product);
                item.put("quantity", entry.getValue());
                item.put("subTotal",
                        product.getPrice().multiply(
                                BigDecimal.valueOf(entry.getValue())
                        )
                );
                cartItems.add(item);
            });
        }

        // Total calculate করো
        BigDecimal cartTotal = cartItems.stream()
                .map(i -> (BigDecimal) i.get("subTotal"))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartTotal", cartTotal);

        return "buyer-cart";
    }

    // Cart এ product add করো
    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Integer productId,
                            @RequestParam(defaultValue = "1") Integer quantity,
                            HttpSession session) {

        @SuppressWarnings("unchecked")
        Map<Integer, Integer> cart =
                (Map<Integer, Integer>) session.getAttribute("cart");

        if (cart == null) cart = new HashMap<>();

        // Already আছে কিনা check করো
        cart.merge(productId, quantity, Integer::sum);
        session.setAttribute("cart", cart);

        return "redirect:/buyer/cart";
    }

    // Cart থেকে product remove করো
    @PostMapping("/cart/remove/{productId}")
    public String removeFromCart(@PathVariable Integer productId,
                                 HttpSession session) {

        @SuppressWarnings("unchecked")
        Map<Integer, Integer> cart =
                (Map<Integer, Integer>) session.getAttribute("cart");

        if (cart != null) {
            cart.remove(productId);
            session.setAttribute("cart", cart);
        }

        return "redirect:/buyer/cart";
    }

    // ── Order ─────────────────────────────────────────────────

    // Order place করো
    @PostMapping("/order/place")
    public String placeOrder(@RequestParam Integer sellerId,
                             @RequestParam String deliveryAddress,
                             @RequestParam String paymentMethod,
                             HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        @SuppressWarnings("unchecked")
        Map<Integer, Integer> cart =
                (Map<Integer, Integer>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            return "redirect:/buyer/cart";
        }

        // Product ও quantity list তৈরি করো
        List<Integer> productIds = new ArrayList<>(cart.keySet());
        List<Integer> quantities = new ArrayList<>(cart.values());

        // Order place করো
        Order order = buyerService.placeOrder(
                userId, sellerId, deliveryAddress, productIds, quantities
        );

        // Payment save করো
        Payment.PaymentMethod method =
                Payment.PaymentMethod.valueOf(paymentMethod.toLowerCase());
        paymentService.createPayment(order.getOrderId(), method);

        // Cart clear করো
        session.removeAttribute("cart");

        return "redirect:/buyer/payment-slip/" + order.getOrderId();
    }

    // Orders list দেখাও
    @GetMapping("/orders")
    public String orders(HttpSession session, Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        model.addAttribute("orders",
                buyerService.getOrdersByBuyer(userId));

        return "buyer-orders";
    }

    // ── Payment Slip ──────────────────────────────────────────

    @GetMapping("/payment-slip/{orderId}")
    public String paymentSlip(@PathVariable Integer orderId,
                              HttpSession session,
                              Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        PaymentService.PaymentSlipInfo slipInfo =
                paymentService.getSlipInfo(orderId);

        model.addAttribute("slip", slipInfo);
        model.addAttribute("orderDetails",
                buyerService.getOrderDetails(orderId));

        return "payment-slip";
    }

    // ── Tracking ──────────────────────────────────────────────

    @GetMapping("/tracking/{orderId}")
    public String tracking(@PathVariable Integer orderId,
                           HttpSession session,
                           Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        model.addAttribute("trackingHistory",
                buyerService.getTrackingHistory(orderId));
        model.addAttribute("latestTracking",
                buyerService.getLatestTracking(orderId));
        model.addAttribute("orderId", orderId);

        return "buyer-tracking";
    }

    // ── Review ────────────────────────────────────────────────

    @PostMapping("/review/add")
    public String addReview(@RequestParam Integer productId,
                            @RequestParam Integer orderId,
                            @RequestParam Integer rating,
                            @RequestParam String comment,
                            HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        buyerService.addReview(userId, productId, orderId, rating, comment);
        return "redirect:/buyer/orders";
    }

    // ── Complaint ─────────────────────────────────────────────

    @GetMapping("/complaint/{orderId}")
    public String complaintPage(@PathVariable Integer orderId,
                                Model model) {
        model.addAttribute("orderId", orderId);
        return "complaint";
    }

    @PostMapping("/complaint/add")
    public String addComplaint(@RequestParam Integer orderId,
                               @RequestParam String issueType,
                               @RequestParam String description,
                               HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        Complaint.IssueType type =
                Complaint.IssueType.valueOf(issueType);

        buyerService.addComplaint(userId, orderId, type, description);
        return "redirect:/buyer/orders";
    }
}