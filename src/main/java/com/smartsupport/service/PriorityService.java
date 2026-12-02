package com.smartsupport.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class PriorityService {

    public static final String PRIORITY_CRITICAL = "Critical";
    public static final String PRIORITY_HIGH = "High";
    public static final String PRIORITY_MEDIUM = "Medium";
    public static final String PRIORITY_LOW = "Low";

    private final Map<String, List<String>> priorityRules;
    private final String defaultPriority;

    public PriorityService() {
        this(
                "system down,complete outage,system crash,data loss,server down,security breach",
                "payment failure,cannot access,urgent,blocked,failed transaction,unable to login,immediately",
                "service issue,connection problem,slow,error,bug,delay,invoice",
                "general enquiry,information request,question,feedback,how to,suggestion",
                PRIORITY_MEDIUM
        );
    }

    @Autowired
    public PriorityService(
            @Value("${app.priority.critical:system down,complete outage,system crash,data loss,server down,security breach}") String criticalKeywords,
            @Value("${app.priority.high:payment failure,cannot access,urgent,blocked,failed transaction,unable to login,immediately}") String highKeywords,
            @Value("${app.priority.medium:service issue,connection problem,slow,error,bug,delay,invoice}") String mediumKeywords,
            @Value("${app.priority.low:general enquiry,information request,question,feedback,how to,suggestion}") String lowKeywords,
            @Value("${app.priority.default:Medium}") String defaultPriority) {
        this.priorityRules = new LinkedHashMap<>();
        this.priorityRules.put(PRIORITY_CRITICAL, parseKeywords(criticalKeywords));
        this.priorityRules.put(PRIORITY_HIGH, parseKeywords(highKeywords));
        this.priorityRules.put(PRIORITY_MEDIUM, parseKeywords(mediumKeywords));
        this.priorityRules.put(PRIORITY_LOW, parseKeywords(lowKeywords));
        this.defaultPriority = (defaultPriority == null || defaultPriority.isBlank()) ? PRIORITY_MEDIUM : defaultPriority.trim();
    }

    public String calculatePriority(String subject, String description) {
        String combinedText = normalizeText(subject) + " " + normalizeText(description);

        for (Map.Entry<String, List<String>> rule : priorityRules.entrySet()) {
            if (containsAnyKeyword(combinedText, rule.getValue())) {
                return rule.getKey();
            }
        }
        return defaultPriority;
    }

    private boolean containsAnyKeyword(String text, List<String> keywords) {
        for (String keyword : keywords) {
            if (!keyword.isEmpty() && text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private List<String> parseKeywords(String rawKeywords) {
        if (rawKeywords == null || rawKeywords.isBlank()) {
            return List.of();
        }
        return Arrays.stream(rawKeywords.split(","))
                .map(String::trim)
                .map(s -> s.toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private String normalizeText(String input) {
        return input == null ? "" : input.toLowerCase(Locale.ROOT).trim();
    }
}
