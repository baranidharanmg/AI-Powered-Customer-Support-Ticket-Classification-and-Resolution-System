package com.smartsupport.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TicketClassifierTest {

    private TicketClassifier classifier;

    @BeforeEach
    void setUp() {
        classifier = new TicketClassifier();
    }

    @Test
    void shouldDetectTechnicalCategory() {
        String category = classifier.classify(
                "Application crash on startup",
                "Software throws an unexpected exception and bug report appears."
        );
        assertEquals("Technical", category);
        assertEquals("Technical Support", classifier.assignDepartment(category));
    }

    @Test
    void shouldDetectBillingCategory() {
        String category = classifier.classify(
                "Duplicate payment charge",
                "Please process a refund for the duplicate invoice transaction."
        );
        assertEquals("Billing", category);
        assertEquals("Finance Support", classifier.assignDepartment(category));
    }

    @Test
    void shouldDetectAccountCategory() {
        String category = classifier.classify(
                "Password reset and login issue",
                "I cannot update my account profile after registration."
        );
        assertEquals("Account", category);
        assertEquals("Account Support", classifier.assignDepartment(category));
    }

    @Test
    void shouldDetectServiceCategory() {
        String category = classifier.classify(
                "Internet network connection drop",
                "Our office wifi service has frequent connection issues."
        );
        assertEquals("Service", category);
        assertEquals("Customer Service", classifier.assignDepartment(category));
    }

    @Test
    void shouldAssignDefaultDepartmentWhenCategoryUnknown() {
        assertEquals("Customer Service", classifier.assignDepartment("Unknown"));
        assertEquals("Customer Service", classifier.assignDepartment(null));
    }

    @Test
    void shouldFallbackToServiceWhenNoKeywordsMatch() {
        String category = classifier.classify("Hello team", "Just checking on availability next week.");
        assertEquals("Service", category);
    }
}
