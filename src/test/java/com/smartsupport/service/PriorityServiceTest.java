package com.smartsupport.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PriorityServiceTest {

    private PriorityService priorityService;

    @BeforeEach
    void setUp() {
        priorityService = new PriorityService();
    }

    @Test
    void shouldAssignCriticalPriorityForOutageKeywords() {
        String priority = priorityService.calculatePriority(
                "System down in production",
                "We are experiencing a complete outage across all regions."
        );
        assertEquals("Critical", priority);
    }

    @Test
    void shouldAssignHighPriorityForUrgentOrPaymentFailure() {
        String priority = priorityService.calculatePriority(
                "Urgent payment failure",
                "Customer cannot access the portal after checkout."
        );
        assertEquals("High", priority);
    }

    @Test
    void shouldAssignMediumPriorityForConnectionProblem() {
        String priority = priorityService.calculatePriority(
                "Intermittent service issue",
                "Facing a minor connection problem on the dashboard."
        );
        assertEquals("Medium", priority);
    }

    @Test
    void shouldAssignLowPriorityForGeneralEnquiry() {
        String priority = priorityService.calculatePriority(
                "General enquiry",
                "Information request regarding office hours."
        );
        assertEquals("Low", priority);
    }

    @Test
    void shouldFallbackToDefaultPriorityWhenNoKeywordsMatch() {
        String priority = priorityService.calculatePriority(
                "Follow up",
                "Checking on yesterday's conversation."
        );
        assertEquals("Medium", priority);
    }
}
