package com.arcrm.controller;

import org.springframework.beans.factory.annotation.Autowired;

import com.arcrm.model.Webhook;
import com.arcrm.service.WebhookService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {
    @Autowired
    private WebhookService webhookService;

        @PostMapping("/create")
        public Webhook createWebhook(@RequestBody Webhook webhookData) {
            return webhookService.createWebhook(webhookData);
        }

        @PutMapping("/update/{id}")
        public Webhook updateWebhook(@PathVariable Long id, @RequestBody Webhook webhookData) {
            return webhookService.updateWebhook(id, webhookData);
        }

        @DeleteMapping("/delete/{id}")
        public void deleteWebhook(@PathVariable Long id) {
            webhookService.deleteWebhook(id);
        }


        @GetMapping("/getall")
        public List<Webhook> getAllWebhooks(@RequestParam(required = false) String leadSource) {
            return webhookService.getAllWebhooks(leadSource);
        }

        @GetMapping("/get/{id}")
        public Webhook getWebhook(@PathVariable Long id) {
            return webhookService.getWebhookById(id);
        }
    


}
