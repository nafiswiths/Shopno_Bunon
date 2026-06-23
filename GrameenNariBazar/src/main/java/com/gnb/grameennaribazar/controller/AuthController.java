// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : AuthController.java
//  Package : com.gnb.grameennaribazar.controller
//  Desc    : Login, Registration ও OTP handle করবে
//            Registration → OTP → Verify → Complete
// ============================================================

package com.gnb.grameennaribazar.controller;

import com.gnb.grameennaribazar.model.User;
import com.gnb.grameennaribazar.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    // ── Home ─────────────────────────────────────────────────

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    // ── Login Page ───────────────────────────────────────────

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ── Login Submit ─────────────────────────────────────────

    @PostMapping("/login")
    public String loginSubmit(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        try {
            User user = authService.login(email, password);

            session.setAttribute("userId",   user.getUserId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("userRole", user.getRole().name());

            return "redirect:" +
                    authService.getDashboardUrl(user.getRole());

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    // ── Register Page ────────────────────────────────────────

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // ── Register Submit — OTP পাঠাও ─────────────────────────

    @PostMapping("/register")
    public String registerSubmit(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String phone,
            @RequestParam String address,
            @RequestParam String role,
            @RequestParam(required = false) String shopName,
            @RequestParam(required = false) String nidNumber,
            @RequestParam(required = false) String shopDescription,
            HttpSession session,
            Model model) {

        try {
            // Registration data save ও OTP পাঠাও
            authService.initiateRegistration(
                    name, email, password, phone,
                    address, role, shopName,
                    nidNumber, shopDescription
            );

            // Email session এ save করো
            // OTP verify page এ লাগবে
            session.setAttribute("pendingEmail", email);
            session.setAttribute("pendingRole", role);

            // OTP page এ redirect করো
            model.addAttribute("email", email);
            return "otp-verify";

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    // ── OTP Verify Page ──────────────────────────────────────

    @GetMapping("/otp-verify")
    public String otpPage(HttpSession session, Model model) {

        String email = (String) session.getAttribute("pendingEmail");
        if (email == null) return "redirect:/register";

        model.addAttribute("email", email);
        return "otp-verify";
    }

    // ── OTP Submit ───────────────────────────────────────────

    @PostMapping("/otp-verify")
    public String otpSubmit(
            @RequestParam String otp,
            HttpSession session,
            Model model) {

        String email = (String) session.getAttribute("pendingEmail");
        String role  = (String) session.getAttribute("pendingRole");

        if (email == null) return "redirect:/register";

        try {
            // OTP verify ও user তৈরি করো
            User user = authService.completeRegistration(email, otp);

            // Session clear করো
            session.removeAttribute("pendingEmail");
            session.removeAttribute("pendingRole");

            // Role অনুযায়ী message দেখাও
            if ("seller".equals(role)) {
                model.addAttribute("success",
                        "Registration সফল! ✅ Admin approve " +
                                "করলে login করতে পারবেন।"
                );
                return "login";
            } else {
                // Auto login
                session.setAttribute("userId",   user.getUserId());
                session.setAttribute("userName", user.getName());
                session.setAttribute("userRole", user.getRole().name());
                
                return "redirect:" + authService.getDashboardUrl(user.getRole());
            }

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("email", email);
            return "otp-verify";
        }
    }

    // ── OTP Resend ───────────────────────────────────────────

    @PostMapping("/otp-resend")
    public String otpResend(HttpSession session, Model model) {

        String email = (String) session.getAttribute("pendingEmail");
        if (email == null) return "redirect:/register";

        try {
            // নতুন OTP পাঠাও
            authService.resendOtp(email);
            model.addAttribute("success",
                    "নতুন OTP পাঠানো হয়েছে! Email check করুন।"
            );
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("email", email);
        return "otp-verify";
    }

    // ── Logout ───────────────────────────────────────────────

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}