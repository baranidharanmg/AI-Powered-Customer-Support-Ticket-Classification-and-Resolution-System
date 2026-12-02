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
public class TicketClassifier {

    public static final String CATEGORY_TECHNICAL = "Technical";
    public static final String CATEGORY_BILLING = "Billing";
    public static final String CATEGORY_ACCOUNT = "Account";
    public static final String CATEGORY_SERVICE = "Service";

    private static final Map<String, String> CATEGORY_TO_DEPARTMENT = Map.of(
            CATEGORY_TECHNICAL, "Technical Support",
            CATEGORY_BILLING, "Finance Support",
            CATEGORY_ACCOUNT, "Account Support",
            CATEGORY_SERVICE, "Customer Service"
    );

    private final Map<String, List<String>> categoryKeywords;

    public TicketClassifier() {
        this(
                "bug,error,crash,exception,application,software,install,update,freeze,slow,glitch",
                "payment,refund,invoice,money,transaction,charge,billing,receipt,card,subscription",
                "login,password,account,profile,registration,signup,username,locked,verification,reset",
                "delivery,network,connection,service,internet,wifi,outage,signal,speed,support"
        );
    }

    @Autowired
    public TicketClassifier(
            @Value("${app.classification.technical:bug,error,crash,exception,application,software,install,update,freeze,slow,glitch}") String technicalKeywords,
            @Value("${app.classification.billing:payment,refund,invoice,money,transaction,charge,billing,receipt,card,subscription}") String billingKeywords,
            @Value("${app.classification.account:login,password,account,profile,registration,signup,username,locked,verification,reset}") String accountKeywords,
            @Value("${app.classification.service:delivery,network,connection,service,internet,wifi,outage,signal,speed,support}") String serviceKeywords) {
        this.categoryKeywords = new LinkedHashMap<>();
        this.categoryKeywords.put(CATEGORY_TECHNICAL, parseKeywords(technicalKeywords));
        this.categoryKeywords.put(CATEGORY_BILLING, parseKeywords(billingKeywords));
        this.categoryKeywords.put(CATEGORY_ACCOUNT, parseKeywords(accountKeywords));
        this.categoryKeywords.put(CATEGORY_SERVICE, parseKeywords(serviceKeywords));
    }

    public String classify(String subject, String description) {
        String combinedText = normalizeText(subject) + " " + normalizeText(description);
        String bestCategory = CATEGORY_SERVICE;
        int highestMatches = 0;

        for (Map.Entry<String, List<String>> entry : categoryKeywords.entrySet()) {
            int matches = countMatches(combinedText, entry.getValue());
            if (matches > highestMatches) {
                highestMatches = matches;
                bestCategory = entry.getKey();
            }
        }
        return bestCategory;
    }

    public String assignDepartment(String category) {
        if (category == null) {
            return CATEGORY_TO_DEPARTMENT.get(CATEGORY_SERVICE);
        }
        return CATEGORY_TO_DEPARTMENT.getOrDefault(category, "Customer Service");
    }

    private int countMatches(String text, List<String> keywords) {
        int count = 0;
        for (String keyword : keywords) {
            if (!keyword.isEmpty() && text.contains(keyword)) {
                count++;
            }
        }
        return count;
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
