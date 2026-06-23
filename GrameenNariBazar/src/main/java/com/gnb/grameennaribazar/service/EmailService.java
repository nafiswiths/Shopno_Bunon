// ============================================================
//  GRAMEEN NARI BAZAR
//  File    : EmailService.java
//  Package : com.gnb.grameennaribazar.service
//  Desc    : OTP email পাঠানোর service
//            Gmail SMTP use করবে
// ============================================================

package com.gnb.grameennaribazar.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    // ── OTP Email পাঠাও ─────────────────────────────────────
    public void sendOtpEmail(String toEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(toEmail);
        message.setSubject("Grameen Nari Bazar — OTP Verification");
        message.setText(
                "আসসালামু আলাইকুম!\n\n" +
                        "আপনার Grameen Nari Bazar Registration OTP:\n\n" +
                        "⭐ " + otp + " ⭐\n\n" +
                        "এই OTP ৫ মিনিট valid থাকবে।\n\n" +
                        "যদি আপনি Registration করেননি তাহলে এই email ignore করুন।\n\n" +
                        "ধন্যবাদ,\n" +
                        "Grameen Nari Bazar Team 🌿"
        );

        mailSender.send(message);
    }

    // ── Welcome Email পাঠাও ─────────────────────────────────
    public void sendWelcomeEmail(String toEmail, String name) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(toEmail);
        message.setSubject("Grameen Nari Bazar — স্বাগতম!");
        message.setText(
                "আসসালামু আলাইকুম " + name + "!\n\n" +
                        "Grameen Nari Bazar এ আপনাকে স্বাগতম! 🌿\n\n" +
                        "আপনার registration সফল হয়েছে।\n\n" +
                        "এখন login করুন এবং আমাদের " +
                        "marketplace explore করুন।\n\n" +
                        "ধন্যবাদ,\n" +
                        "Grameen Nari Bazar Team 🌿"
        );

        mailSender.send(message);
    }
}