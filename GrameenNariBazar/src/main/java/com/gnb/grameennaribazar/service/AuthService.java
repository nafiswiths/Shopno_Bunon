// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : AuthService.java
//  Package : com.gnb.grameennaribazar.service
//  Desc    : Authentication এর business logic
//            OTP based registration
//            Email অথবা Phone দিয়ে login
// ============================================================

package com.gnb.grameennaribazar.service;

import com.gnb.grameennaribazar.model.Seller;
import com.gnb.grameennaribazar.model.User;
import com.gnb.grameennaribazar.repository.SellerRepository;
import com.gnb.grameennaribazar.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private OtpService otpService;

    @Autowired
    private EmailService emailService;

    // ── Pending Registration Store ───────────────────────────
    //    OTP verify হওয়ার আগ পর্যন্ত data এখানে থাকবে
    private final Map<String, PendingUser> pendingUsers
            = new HashMap<>();

    // ── Step 1: Registration data save ও OTP পাঠাও ──────────
    public void initiateRegistration(String name, String email,
                                     String password, String phone,
                                     String address, String role,
                                     String shopName,
                                     String nidNumber,
                                     String shopDescription) {

        // Email already আছে কিনা check করো
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException(
                    "এই email দিয়ে আগেই account আছে!"
            );
        }

        // Phone already আছে কিনা check করো
        if (userRepository.findByPhone(phone).isPresent()) {
            throw new RuntimeException(
                    "এই phone number দিয়ে আগেই account আছে!"
            );
        }

        // Pending data store করো
        pendingUsers.put(email, new PendingUser(
                name, email, password, phone,
                address, role, shopName,
                nidNumber, shopDescription
        ));

        // OTP generate ও email পাঠাও
        String otp = otpService.generateOtp(email);
        emailService.sendOtpEmail(email, otp);
    }

    // ── Step 2: OTP verify করো ও user তৈরি করো ─────────────
    public User completeRegistration(String email, String otp) {

        // OTP verify করো
        if (!otpService.verifyOtp(email, otp)) {
            throw new RuntimeException(
                    "OTP ভুল অথবা মেয়াদ শেষ! আবার চেষ্টা করুন।"
            );
        }

        // Pending data নাও
        PendingUser pending = pendingUsers.get(email);
        if (pending == null) {
            throw new RuntimeException(
                    "Registration data পাওয়া যায়নি! আবার চেষ্টা করুন।"
            );
        }

        // User তৈরি করো
        User user = new User();
        user.setName(pending.name);
        user.setEmail(pending.email);
        user.setPassword(pending.password);
        user.setPhone(pending.phone);
        user.setAddress(pending.address);
        user.setRole(User.Role.valueOf(pending.role));
        User savedUser = userRepository.save(user);

        // Seller হলে shop info save করো
        if (pending.role.equals("seller")
                && pending.shopName != null
                && !pending.shopName.isEmpty()) {

            Seller seller = new Seller();
            seller.setUser(savedUser);
            seller.setShopName(pending.shopName);
            seller.setNidNumber(pending.nidNumber);
            seller.setShopDescription(pending.shopDescription);
            seller.setVerificationStatus(
                    Seller.VerificationStatus.pending
            );
            sellerRepository.save(seller);
        }

        // Pending data delete করো
        pendingUsers.remove(email);

        // Welcome email পাঠাও
        emailService.sendWelcomeEmail(email, pending.name);

        return savedUser;
    }

    // ── Login — email অথবা phone দিয়ে ───────────────────────
    public User login(String emailOrPhone, String password) {

        // আগে email দিয়ে খোঁজো
        Optional<User> userOpt =
                userRepository.findByEmail(emailOrPhone);

        // না পেলে phone দিয়ে খোঁজো
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByPhone(emailOrPhone);
        }

        // User না থাকলে
        if (userOpt.isEmpty()) {
            throw new RuntimeException(
                    "এই email/phone দিয়ে কোনো account নেই! " +
                            "আগে Register করুন।"
            );
        }

        User user = userOpt.get();

        // Password ভুল হলে
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException(
                    "Password ভুল! আবার চেষ্টা করুন।"
            );
        }

        return user;
    }

    // ── Role দিয়ে dashboard URL ──────────────────────────────
    public String getDashboardUrl(User.Role role) {
        return switch (role) {
            case seller   -> "/seller/dashboard";
            case buyer    -> "/buyer/dashboard";
            case admin    -> "/admin/dashboard";
            case delivery -> "/delivery/dashboard";
        };
    }

    // ── Helper Methods ───────────────────────────────────────
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Integer userId) {
        return userRepository.findById(userId);
    }

    public User updateUser(User user) {
        return userRepository.save(user);
    }

    // ── Pending User — inner class ───────────────────────────
    private static class PendingUser {
        String name, email, password, phone;
        String address, role, shopName;
        String nidNumber, shopDescription;

        PendingUser(String name, String email,
                    String password, String phone,
                    String address, String role,
                    String shopName, String nidNumber,
                    String shopDescription) {
            this.name = name;
            this.email = email;
            this.password = password;
            this.phone = phone;
            this.address = address;
            this.role = role;
            this.shopName = shopName;
            this.nidNumber = nidNumber;
            this.shopDescription = shopDescription;
        }
    }
    // ── OTP Resend ───────────────────────────────────────────
    public void resendOtp(String email) {

        // Pending user আছে কিনা check করো
        if (!pendingUsers.containsKey(email)) {
            throw new RuntimeException(
                    "Registration data পাওয়া যায়নি! আবার Register করুন।"
            );
        }

        // নতুন OTP generate ও পাঠাও
        String otp = otpService.generateOtp(email);
        emailService.sendOtpEmail(email, otp);
    }
}