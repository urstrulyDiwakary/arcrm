package com.arcrm.service.impl;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TemplatingService {

    /**
     * Processes the template content, replacing placeholders like {{key}} with actual data.
     *
     * @param templateContent The raw template string.
     * @param data            A map of key-value pairs for replacement.
     * @return The processed content.
     */
    public String processTemplate(String templateContent, Map<String, Object> data) {
        if (templateContent == null || data == null || data.isEmpty()) {
            return templateContent;
        }

        String processedContent = templateContent;
        // Regex to find {{key}} placeholders
        Pattern pattern = Pattern.compile("\\{\\{(\\w+)\\}\\}");
        Matcher matcher = pattern.matcher(processedContent);

        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1); // Extract the key inside {{}}
            Object value = data.get(key);
            if (value != null) {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(value.toString()));
            } else {
                // If data is not found, leave the placeholder as is or replace with empty string
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(0)));
            }
        }
        matcher.appendTail(sb);

        return sb.toString();
    }
}