package com.arcrm.controller;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.model.PasswordResetToken;
import com.arcrm.model.User;
import com.arcrm.repository.PasswordResetTokenRepository;
import com.arcrm.repository.UserRepository;
import com.arcrm.service.impl.NotificationService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/password")
public class PasswordResetController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepo;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/request")
    public ResponseEntity<?> requestReset(@RequestParam String email, HttpServletRequest request) {
        User user = userRepository.findByemail(email);
        if (user == null) return ResponseEntity.badRequest().body("User not found");

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate();
        tokenRepo.save(resetToken);

        String appUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        String resetLink = appUrl + "/set-new-password.html?token=" + token;
        notificationService.sendNotification(26L, Map.of("resetLink", resetLink, "assigneeEmail",user.getEmail()));

        return ResponseEntity.ok("Reset link sent to your email");
    }

    @PostMapping("/reset")
    public ResponseEntity<?> resetPassword(@RequestParam String token, @RequestParam String newPassword) {
        PasswordResetToken resetToken = tokenRepo.findByToken(token);
        if (resetToken == null || resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("Token is invalid or expired");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        tokenRepo.delete(resetToken); // Invalidate token

        return ResponseEntity.ok("Password successfully updated");
    }
}
