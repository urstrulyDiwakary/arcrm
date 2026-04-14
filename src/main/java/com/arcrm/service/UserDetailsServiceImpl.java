package com.arcrm.service;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.User;
import com.arcrm.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	public UserDetails loadUserByUsername(String userEmail) throws UsernameNotFoundException {
		User appUser = userRepository.findByemail(userEmail);
		if (appUser == null) {
			throw new UsernameNotFoundException("User not found with username: " + userEmail);
		}
		return new CustomUser(appUser);

	}

	public User saveUser(User user) {
		// bCrypting the and and saved it Db.
		log.info(getLoginUser() + " is saving user: {}", user);
		User existingUser = userRepository.findById(user.getEmail()).orElse(null);
		log.info("Exisiting User : {}", existingUser);
		if (existingUser != null && (user.getPassword() == null || user.getPassword().isEmpty())) {
			log.info("Retaining existing password for user: {}", user.getUserid());
			user.setPassword(existingUser.getPassword()); // Retain the existing user's ID to update the record
		} else {
			log.info("Encoding password for user: {}", user.getUserid());
			// If the password is not provided, it will be set to null
			if (user.getPassword() != null && !user.getPassword().isEmpty())
				user.setPassword(passwordEncoder.encode(user.getPassword()));
	}
		return userRepository.save(user);
	}

	// return the current user details
	public String getLoginUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		log.info("Authentication: {}", authentication);
		log.info("Principal: {}", ((UserDetails) authentication.getPrincipal()).getUsername());
		// Check if the authentication is not null and if the principal is an instance of User

		if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
			return ((UserDetails) authentication.getPrincipal()).getUsername();
		} else
			return null;
	}

    public boolean checkPassword(User user, String currentPassword) {
        // Check if the current password matches the user's password
		return passwordEncoder.matches(currentPassword, user.getPassword());
    }

    public void updatePassword(User user, String newPassword) {
        // Update the user's password with the new password
		user.setPassword(passwordEncoder.encode(newPassword));
		userRepository.save(user);
    }
}
