package com.arcrm.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import com.arcrm.filter.DistributionRuleFilter;
import com.arcrm.filter.JwtAuthenticationFilter;
import com.arcrm.service.UserDetailsServiceImpl;

@Configuration
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final DistributionRuleFilter distributionRuleFilter;
    public SecurityConfig(UserDetailsServiceImpl userDetailsService, JwtAuthenticationFilter jwtAuthenticationFilter, DistributionRuleFilter distributionRuleFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.distributionRuleFilter = distributionRuleFilter;
    }

    @Autowired
    private CustomLoginSuccessHandler successHandler;


    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(request -> {
            CorsConfiguration config = new CorsConfiguration();
            // config.setAllowedOrigins(List.of("*"));
            config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
            config.setAllowedHeaders(List.of("*"));
            return config;
            }))
            .csrf().disable()
            .headers(headers -> headers
            .frameOptions(frameOptions -> frameOptions.sameOrigin())
            )
            .authenticationProvider(authenticationProvider()) // Explicitly set the AuthenticationProvider
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            // .addFilterAfter(distributionRuleFilter, JwtAuthenticationFilter.class)
            .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/send-notifications","api/password/request","api/password/reset","/api/auth/login", "/api/auth/verfiy","/login.html", "/reset-password.html","/set-new-password.html","/css/**", "/js/**", "/image/**").permitAll()
            .requestMatchers(HttpMethod.POST, "/saveUser").permitAll()
            .requestMatchers("/api/leadsUser").permitAll()
            .requestMatchers("/api/getUsers").permitAll()
            .requestMatchers("/api/adduser").hasAuthority("ADMIN")
            .requestMatchers("/api/organization").permitAll()
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/manager/**").hasRole("MANAGER")
            .requestMatchers("/employee/**").hasRole("EMPLOYEE")
            .requestMatchers("/users.html","administration.html","notifications.html","custom_forms.html","integration.html").hasAuthority("ADMIN")
//            .requestMatchers("/api/**").permitAll()
//            .requestMatchers( "/ws/**").permitAll() // Allow WebSocket connections
            // .requestMatchers("/user/**").permitAll() // Allow user-related endpoints
            .anyRequest().authenticated()

            )
            .exceptionHandling(exception -> exception
            .accessDeniedPage("/unauthorized.html") // Redirect to unauthorized page
            )
            .formLogin(form -> form
            .loginPage("/login.html")
            .loginProcessingUrl("/perform_login")
            .successHandler(successHandler) // <-- audit log on success
            .defaultSuccessUrl("/", true) // Render home.html for /
            .failureUrl("/login.html?error=true")
            .permitAll()
            )
            .logout(logout -> logout
            .logoutUrl("/perform_logout")
            .logoutSuccessUrl("/login.html")
            .permitAll()
            );

        return http.build();
    }
}