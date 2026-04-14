package com.arcrm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.arcrm.dto.LoginRequest;
import com.arcrm.model.NotificationTemplate;
import com.arcrm.model.User;
import com.arcrm.repository.UserRepository;
import com.arcrm.service.impl.EmailNotificationSender;
import com.arcrm.service.impl.NotificationService;
import com.arcrm.util.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

@Controller
@RequestMapping("/api/auth")
@Slf4j
public class LoginController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;
    // Method to return the custom login page

    public static Map<String, String> userFcmTokenMap = new ConcurrentHashMap<>();
    static {
        userFcmTokenMap = new ConcurrentHashMap<>();
    }

    @GetMapping("/login")
    public ModelAndView login() {
        return new ModelAndView("login");
    }

    // Add more methods if you have other custom pages or need to handle more
    // requests,
    // For example, a custom success handler that directs users based on roles can
    // be implemented here.

    // Example method to handle redirection after login based on roles or other
    // conditions
    @GetMapping("/postLogin")
    public ModelAndView postLogin() {
        ModelAndView modelAndView = new ModelAndView();
        // logic to determine which page to redirect to
        modelAndView.setViewName("redirect:/home.html"); // for example, redirecting to home
        return modelAndView;
    }

    @PostMapping(value = "/login", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()));
            UserDetails userDetails = userDetailsService.loadUserByUsername(authentication.getName());
            String authority = userDetails.getAuthorities().stream()
                    .findFirst()
                    .map(Object::toString)
                    .orElse(null);
            String token = jwtUtil.generateToken(authentication.getName(), authority);
            User user = userRepository.findByemail(userDetails.getUsername());
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("email", userDetails.getUsername());
            response.put("role", authority);
            response.put("userName", user.getUsername());
            userFcmTokenMap.put(userDetails.getUsername(), loginRequest.getFcmToken());
            log.info("User logged in successfully" + userFcmTokenMap);
            return ResponseEntity.ok(response);

        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("{\"error\": \"Invalid username or password\"}");
        }
    }

    @GetMapping("/verify")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        Optional<User> optionalUser = userRepository.findByVerificationToken(token);
        if (optionalUser.isEmpty())
            return ResponseEntity.badRequest().body("Invalid token");

        User user = optionalUser.get();

        if (user.getTokenExpiry().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("Token expired");
        }

        user.setEmailVerified(true);
        user.setVerificationToken(null);
        user.setTokenExpiry(null);
        userRepository.save(user);

        return ResponseEntity.ok("Email verified successfully!");
    }

    @PostMapping("/send-verification")
    public ResponseEntity<?> resendToken(@RequestParam String email, HttpServletRequest request) {
        User user = userRepository.findByemail(email);
        if (user.isEmailVerified())
            return ResponseEntity.ok("Already verified");

        String token = UUID.randomUUID().toString();
        user.setVerificationToken(token);
        user.setTokenExpiry(LocalDateTime.now().plusHours(24));
        userRepository.save(user);
        String appUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");

        String link = appUrl + "/api/auth/verify?token=" + token;

        notificationService.sendNotification(17L,Map.of("verificationLink",link,"username",user.getUsername(),"assigneeEmail",email));

        return ResponseEntity.ok("Verification email resent");
    }

}
