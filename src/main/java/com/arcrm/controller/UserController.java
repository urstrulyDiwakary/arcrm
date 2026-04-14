package com.arcrm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.arcrm.model.User;
import com.arcrm.repository.UserRepository;
import com.arcrm.service.UserDetailsServiceImpl;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:8085") // ✅ Allow frontend access
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    // ✅ Handles JSON and Form submissions correctly
    @PostMapping(value = "/adduser", consumes = "application/json")
    public ResponseEntity<?> createUser(@RequestBody User user) {
        try {
            logger.info("Received user creation request: {}", user);
            User savedUser = userDetailsService.saveUser(user);
            logger.info("User saved successfully with ID: {}", savedUser.getUserid());

            return ResponseEntity.ok("✅ User saved successfully!");
        } catch (Exception e) {
            logger.error("❌ Error saving user: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("Error saving user: " + e.getMessage());
        }
    }

    // ✅ Debugging endpoint to check if API is reachable
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("✅ API is up and running!");
    }
    
    @Autowired
    private UserRepository userRepository;

    // ✅ New API: Fetch all users with required attributes
    @GetMapping("/getUsers")
    public ResponseEntity<List<User>> getUsersList() {
        List<User> usersList = userRepository.findAll();
        List<User> filteredUsers = usersList.stream()
                .map(user -> {
                    User filteredUser = user;
                    filteredUser.setPassword(null); // Remove password
                    return filteredUser;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(filteredUsers);
    }
    
   
    
    @GetMapping("/checkProfile")
    public boolean checkProfile(@RequestParam String profile) {
        String[] profiles = profile.split(",");
        for (String p : profiles) {
            if (userRepository.findByemail(userDetailsService.getLoginUser()).getProfile().name().equals(p.trim())) {
                return true;
            }
        }
    	return false;
    }
    
    @GetMapping("/getProfile")
    public String getProfile() {
    	return userRepository.findByemail(userDetailsService.getLoginUser()).getProfile().name();
    }
    @GetMapping("/getUsername")
    public String getUserName() {
    	return (userRepository.findByemail(userDetailsService.getLoginUser())).getUsername();    
    	}
    
   @GetMapping("/getCurrentUser")
   public User getCurrentUser() {
       return userRepository.findByemail(userDetailsService.getLoginUser());
   }
   
   @PostMapping("/change-password")
   public Map<String,String> changePasword(@RequestBody Map<String,String> param) {
    try {
        String currentPassword = param.get("currentPassword");
        String newPassword = param.get("newPassword");

        User user = userRepository.findByemail(userDetailsService.getLoginUser());

        if (!userDetailsService.checkPassword(user, currentPassword)) {
         return Map.of("message", "❌ Current password is incorrect");
        }

        userDetailsService.updatePassword(user, newPassword);
        return Map.of("message", "✅ Password changed successfully");
    } catch (Exception e) {
        logger.error("❌ Error changing password: {}", e.getMessage(), e);
        return Map.of("message", "❌ Error changing password: " + e.getMessage());
    }
   }
   
}