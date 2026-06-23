// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : OtpService.java
//  Package : com.gnb.grameennaribazar.service
//  Desc    : OTP generate, store ও verify করবে
//            OTP 6 digit, 5 মিনিট valid থাকবে
// ============================================================

package com.gnb.grameennaribazar.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class OtpService {

    // ── OTP store করার জন্য — email → {otp, expiry} ──────────
    private final Map<String, OtpData> otpStore = new HashMap<>();

    // ── OTP generate করো — 6 digit ──────────────────────────
    public String generateOtp(String email) {
        // 6 digit random OTP
        String otp = String.format("%06d",
                new Random().nextInt(999999));

        // OTP store করো — 5 মিনিট valid
        otpStore.put(email, new OtpData(otp,
                LocalDateTime.now().plusMinutes(5)));

        return otp;
    }

    // ── OTP verify করো ───────────────────────────────────────
    public boolean verifyOtp(String email, String otp) {

        OtpData data = otpStore.get(email);

        // OTP নেই
        if (data == null) return false;

        // Expired হয়ে গেছে
        if (LocalDateTime.now().isAfter(data.expiry)) {
            otpStore.remove(email);
            return false;
        }

        // OTP মিলেছে
        if (data.otp.equals(otp)) {
            otpStore.remove(email); // একবার use হলে delete
            return true;
        }

        return false;
    }

    // ── OTP data class ───────────────────────────────────────
    private static class OtpData {
        String otp;
        LocalDateTime expiry;

        OtpData(String otp, LocalDateTime expiry) {
            this.otp = otp;
            this.expiry = expiry;
        }
    }
}