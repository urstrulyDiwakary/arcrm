package com.arcrm.config;

import com.arcrm.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private AuditLogService auditLogService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        String username = authentication.getName();
        String userAgent = request.getHeader("User-Agent");
        String ip = request.getRemoteAddr();
        String device = isMobile(userAgent) ? "Mobile" : "Web";
        auditLogService.log(username, "Login Screen", "LOGIN", "User logged in", device, ip);

        response.sendRedirect("/home.html"); // Or redirect to a specific dashboard
    }

	public boolean isMobile(String userAgent) {
    if (userAgent == null) return false;
    String ua = userAgent.toLowerCase();
    return ua.contains("mobi") || ua.contains("android") || ua.contains("iphone") || ua.contains("ipad");
}

}
