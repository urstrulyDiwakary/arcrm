package com.arcrm.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Transient;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "users")
@ToString
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

	@Id
	@Email(message = "Please enter a valid email")
	@NotBlank(message = "Email is required")
	private String email;

	@NotBlank(message = "Username is required")
	@Column(unique = true)
	private String username;

	@NotBlank(message = "Password is required")
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	private String password; // Added password attribute

	@Enumerated(EnumType.STRING)
	// @NotBlank(message = "Profile is required")
	private Profile profile;

	private String role;

	private String mobile;

	private String reportingTo;

	private String userStatus;

	private String loginAllowed;

	private Boolean isLocked;

	private String gender;

	private String userid;

	private boolean emailVerified = false;

	private String verificationToken;

	@Column(name = "verification_token_expiry")
	private LocalDateTime tokenExpiry;

}
