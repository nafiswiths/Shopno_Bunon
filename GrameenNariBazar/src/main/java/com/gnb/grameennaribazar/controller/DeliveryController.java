// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : DeliveryController.java
//  Package : com.gnb.grameennaribazar.controller
//  Desc    : Delivery Person এর সব pages handle করবে
//            Assigned orders দেখা, Status update করা,
//            Delivery history দেখা
// ============================================================

package com.gnb.grameennaribazar.controller;

import com.gnb.grameennaribazar.model.*;
import com.gnb.grameennaribazar.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/delivery")
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    // ── Dashboard — Assigned Orders ──────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("delivery")) return "redirect:/login";

        Integer userId = (Integer) session.getAttribute("userId");

        // Delivery person খোঁজো
        Optional<DeliveryPerson> dpOpt =
                deliveryService.findByUserId(userId);

        if (dpOpt.isEmpty()) return "redirect:/login";

        DeliveryPerson dp = dpOpt.get();

        // Assigned orders দেখাও
        model.addAttribute("assignedOrders",
                deliveryService.getAssignedOrders(dp.getDeliveryPersonId()));
        model.addAttribute("deliveryPerson", dp);
        model.addAttribute("completedDeliveries",
                deliveryService.getCompletedDeliveries(dp.getDeliveryPersonId()));

        return "delivery-dashboard";
    }

    // ── Status Update Page ───────────────────────────────────

    @GetMapping("/status/{orderId}")
    public String statusPage(@PathVariable Integer orderId,
                             HttpSession session,
                             Model model) {

        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("delivery")) return "redirect:/login";

        Integer userId = (Integer) session.getAttribute("userId");

        Optional<DeliveryPerson> dpOpt =
                deliveryService.findByUserId(userId);

        if (dpOpt.isEmpty()) return "redirect:/login";

        // Tracking history দেখাও
        model.addAttribute("trackingHistory",
                deliveryService.getTrackingHistory(orderId));
        model.addAttribute("latestStatus",
                deliveryService.getLatestStatus(orderId));
        model.addAttribute("orderId", orderId);
        model.addAttribute("deliveryPerson", dpOpt.get());

        return "delivery-status";
    }

    // ── Status Update Submit ─────────────────────────────────

    @PostMapping("/status/update")
    public String updateStatus(@RequestParam Integer orderId,
                               @RequestParam String status,
                               @RequestParam(required = false) String note,
                               HttpSession session) {

        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equals("delivery")) return "redirect:/login";

        Integer userId = (Integer) session.getAttribute("userId");

        Optional<DeliveryPerson> dpOpt =
                deliveryService.findByUserId(userId);

        if (dpOpt.isEmpty()) return "redirect:/login";

        // Status update করো
        DeliveryTracking.TrackingStatus trackingStatus =
                DeliveryTracking.TrackingStatus.valueOf(status);

        deliveryService.updateStatus(
                orderId,
                dpOpt.get().getDeliveryPersonId(),
                trackingStatus,
                note
        );

        return "redirect:/delivery/dashboard";
    }
}