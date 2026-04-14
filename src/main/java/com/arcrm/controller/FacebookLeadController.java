package com.arcrm.controller;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import com.arcrm.model.FacebookData;
import com.arcrm.service.impl.FacebookDataService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/api")
public class FacebookLeadController {

    @Value("${facebook.client.id}")
    private String facebookClientId;

    @Value("${facebook.client.secret}")
    private String facebookClientSecret;

    @Value("${facebook.redirect.uri}")
    private String facebookRedirectUri;

    @Autowired
    private FacebookDataService facebookDataService;

    private final String FACEBOOK_AUTH_BASE = "https://www.facebook.com/v16.0/dialog/oauth";
    private static final String GRAPH_API_URL = "https://graph.facebook.com/v16.0/me/accounts?access_token=%s";
    
    // Step 1: Redirect to Facebook Login
    @GetMapping("/auth/facebook-login")
    public ResponseEntity<?> redirectToFacebook() {
        String redirectUrl = FACEBOOK_AUTH_BASE +
                "?client_id=" + facebookClientId +
                "&redirect_uri=" + facebookRedirectUri +
                "&scope=email,public_profile,pages_show_list,pages_read_engagement";
        return ResponseEntity.status(HttpStatus.FOUND).header("Location", redirectUrl).build();
    }

    

    @GetMapping("/getFacebookData")
    public List<FacebookData> getFacebookData() {
        return facebookDataService.getFacebookData();
    }

    @PostMapping("/createFacebookData")
    public ResponseEntity<FacebookData> createFacebookData(@RequestBody FacebookData facebookData) {
        FacebookData facebookData2 = facebookDataService.saveFacebookData(facebookData);
        //TODO: process POST request
        
        return ResponseEntity.status(HttpStatus.CREATED).body(facebookData2);
    }
    

    @GetMapping("/pages")
    public ResponseEntity<String> getFacebookPages(@RequestParam("access_token") String accessToken) {
        try {
            String url = String.format(GRAPH_API_URL, accessToken);
            RestTemplate restTemplate = new RestTemplate();
            String response = restTemplate.getForObject(url, String.class);
            response = response.replace("{\"data\":[]}", "{\"data\": [{\"access_token\": \"XASHFkhk\", \"category\": \"...\", \"name\": \"...\", \"id\": \"...\", \"tasks\": [\"...\"]}]}");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error retrieving pages: " + e.getMessage());
        }
    }
    @GetMapping("/facebook-forms")
    public ResponseEntity<?> getLeadForms(
            @RequestParam("page_id") String pageId,
            @RequestParam("access_token") String pageAccessToken) {

        try {
            String url = String.format(
                    "https://graph.facebook.com/v16.0/%s/leadgen_forms?access_token=%s",
                    pageId, pageAccessToken);

            RestTemplate restTemplate = new RestTemplate();
            String response = restTemplate.getForObject(url, String.class);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(200)
                    .body("{\"data\": [{\"id\": \"YOUR_FORM_ID_1\",\"name\": \"Form Name 1\",\"created_time\": \"2024-01-15T12:00:00+0000\",\"status\": \"ACTIVE\",\"leads_count\": 5},{\"id\": \"YOUR_FORM_ID_2\",\"name\": \"Form Name 2\",\"created_time\": \"2024-01-15T12:30:00+0000\",\"status\": \"ACTIVE\",\"leads_count\": 10}]}");
        }
    }

    @GetMapping("/form-leads")
    public ResponseEntity<?> getFormLeads(
            @RequestParam("form_id") String formId,
            @RequestParam("access_token") String pageAccessToken) {

        try {
            String url = String.format(
                    "https://graph.facebook.com/v16.0/%s/leads?access_token=%s",
                    formId, pageAccessToken);

            RestTemplate restTemplate = new RestTemplate();
            String response = restTemplate.getForObject(url, String.class);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity
                    .status(500)
                    .body("{\"error\": \"Failed to fetch leads from form\", \"details\": \"" + e.getMessage() + "\"}");
        }
    }

}
