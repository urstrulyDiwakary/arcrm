package com.arcrm.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import com.arcrm.model.FacebookData;
import com.arcrm.service.impl.FacebookDataService;

import lombok.extern.slf4j.Slf4j;


@Controller
@Slf4j
public class HomeController {
    @Value("${facebook.client.id}")
    private String facebookClientId;

    @Value("${facebook.client.secret}")
    private String facebookClientSecret;

    @Value("${facebook.redirect.uri}")
    private String facebookRedirectUri;

    @Autowired
    private FacebookDataService facebookDataService;

    private final String FACEBOOK_TOKEN_ENDPOINT = "https://graph.facebook.com/v16.0/oauth/access_token";

    @GetMapping("/")
    public String home() {
        return "home.html";
    }

    // Step 2: Facebook Redirect Callback
    @GetMapping("/auth/callback")
    public ResponseEntity<String> handleFacebookCallback(@RequestParam("code") String code) {
        log.info("Received Facebook OAuth code: {}", code);
        try {
            String tokenUrl = FACEBOOK_TOKEN_ENDPOINT +
                    "?client_id=" + facebookClientId +
                    "&redirect_uri=" + facebookRedirectUri +
                    "&client_secret=" + facebookClientSecret +
                    "&code=" + code;

                    
            RestTemplate restTemplate = new RestTemplate();
            Map<String,String> response = restTemplate.getForObject(tokenUrl, HashMap.class);
            String userDetailsUrl = "https://graph.facebook.com/me?access_token=" + response.get("access_token");
            Map<String, String> userDetails = restTemplate.getForObject(userDetailsUrl, HashMap.class);
            String userName = userDetails.get("name");
            String userId = userDetails.get("id");
            facebookDataService.saveFacebookData(new FacebookData(userId, userName, response.get("access_token"), null, null, null, null));
            
    } catch (Exception e) {
        log.error("Error during Facebook OAuth callback", e);
    }
    String html = """
<html>
    <body>
        <script>
            // You can store token/code in localStorage or pass back to opener
            window.close();
        </script>
        <p>You can close this window now.</p>
    </body>
</html>
""";
    return ResponseEntity.ok().header("Content-Type", "text/html").body(html);
    }
}
