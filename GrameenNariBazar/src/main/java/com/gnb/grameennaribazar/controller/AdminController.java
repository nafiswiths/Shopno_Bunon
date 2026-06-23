// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : AdminController.java
//  Package : com.gnb.grameennaribazar.controller
// ============================================================

package com.gnb.grameennaribazar.controller;

import com.gnb.grameennaribazar.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // ── Dashboard ────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";

        try {
            model.addAttribute("totalUsers",     adminService.getTotalUsers());
            model.addAttribute("totalSellers",   adminService.getTotalSellers());
            model.addAttribute("totalProducts",  adminService.getTotalProducts());
            model.addAttribute("totalOrders",    adminService.getTotalOrders());
            model.addAttribute("totalRevenue",   adminService.getTotalRevenue());
            model.addAttribute("openComplaints", adminService.getOpenComplaintsCount());
            model.addAttribute("pendingSellers", adminService.getPendingSellersCount());
            model.addAttribute("pendingProducts",adminService.getPendingProductsCount());
        } catch (Exception e) {
            // কোনো error হলেও dashboard দেখাবে
            model.addAttribute("totalUsers",     0);
            model.addAttribute("totalSellers",   0);
            model.addAttribute("totalProducts",  0);
            model.addAttribute("totalOrders",    0);
            model.addAttribute("totalRevenue",   0);
            model.addAttribute("openComplaints", 0);
            model.addAttribute("pendingSellers", 0);
            model.addAttribute("pendingProducts",0);
        }

        return "admin-dashboard";
    }

    // ── Seller Management ────────────────────────────────────

    @GetMapping("/sellers")
    public String sellers(HttpSession session, Model model) {

        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";

        try {
            model.addAttribute("pendingSellers",  adminService.getPendingSellers());
            model.addAttribute("approvedSellers", adminService.getApprovedSellers());
            model.addAttribute("allSellers",      adminService.getAllSellers());
        } catch (Exception e) {
            model.addAttribute("pendingSellers",  new java.util.ArrayList<>());
            model.addAttribute("approvedSellers", new java.util.ArrayList<>());
            model.addAttribute("allSellers",      new java.util.ArrayList<>());
        }

        return "admin-sellers";
    }

    @PostMapping("/sellers/approve/{sellerId}")
    public String approveSeller(@PathVariable Integer sellerId,
                                HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";
        adminService.approveSeller(sellerId);
        return "redirect:/admin/sellers";
    }

    @PostMapping("/sellers/reject/{sellerId}")
    public String rejectSeller(@PathVariable Integer sellerId,
                               HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";
        adminService.rejectSeller(sellerId);
        return "redirect:/admin/sellers";
    }

    // ── Product Management ───────────────────────────────────

    @GetMapping("/products")
    public String products(HttpSession session, Model model) {

        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";

        try {
            model.addAttribute("pendingProducts",  adminService.getPendingProducts());
            model.addAttribute("approvedProducts", adminService.getApprovedProducts());
            model.addAttribute("allProducts",      adminService.getAllProducts());
        } catch (Exception e) {
            model.addAttribute("pendingProducts",  new java.util.ArrayList<>());
            model.addAttribute("approvedProducts", new java.util.ArrayList<>());
            model.addAttribute("allProducts",      new java.util.ArrayList<>());
        }

        return "admin-products";
    }

    @PostMapping("/products/approve/{productId}")
    public String approveProduct(@PathVariable Integer productId,
                                 HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";
        adminService.approveProduct(productId);
        return "redirect:/admin/products";
    }

    @PostMapping("/products/reject/{productId}")
    public String rejectProduct(@PathVariable Integer productId,
                                HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";
        adminService.rejectProduct(productId);
        return "redirect:/admin/products";
    }

    // ── Orders ───────────────────────────────────────────────

    @GetMapping("/orders")
    public String orders(HttpSession session, Model model) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";

        try {
            model.addAttribute("allOrders", adminService.getAllOrders());
        } catch (Exception e) {
            model.addAttribute("allOrders", new java.util.ArrayList<>());
        }

        return "admin-dashboard";
    }

    // ── Complaints ───────────────────────────────────────────

    @GetMapping("/complaints")
    public String complaints(HttpSession session, Model model) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";

        try {
            model.addAttribute("openComplaints", adminService.getOpenComplaints());
            model.addAttribute("allComplaints",  adminService.getAllComplaints());
        } catch (Exception e) {
            model.addAttribute("openComplaints", new java.util.ArrayList<>());
            model.addAttribute("allComplaints",  new java.util.ArrayList<>());
        }

        return "admin-dashboard";
    }

    @PostMapping("/complaints/review/{complaintId}")
    public String reviewComplaint(@PathVariable Integer complaintId,
                                  HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";
        adminService.reviewComplaint(complaintId);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/complaints/resolve/{complaintId}")
    public String resolveComplaint(@PathVariable Integer complaintId,
                                   HttpSession session) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";
        adminService.resolveComplaint(complaintId);
        return "redirect:/admin/dashboard";
    }

    // ── Delivery ─────────────────────────────────────────────

    @GetMapping("/delivery")
    public String deliveryPersons(HttpSession session, Model model) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("admin")) return "redirect:/login";

        try {
            model.addAttribute("deliveryPersons",
                    adminService.getAllDeliveryPersons());
        } catch (Exception e) {
            model.addAttribute("deliveryPersons",
                    new java.util.ArrayList<>());
        }

        return "admin-dashboard";
    }
}