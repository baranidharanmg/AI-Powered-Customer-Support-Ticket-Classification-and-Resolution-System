package com.smartsupport.service;

import com.smartsupport.dto.TicketRequest;
import com.smartsupport.dto.TicketStatsResponse;
import com.smartsupport.entity.Ticket;
import com.smartsupport.exception.InvalidTicketException;
import com.smartsupport.exception.ResourceNotFoundException;
import com.smartsupport.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class TicketService {

    public static final String STATUS_OPEN = "Open";
    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_RESOLVED = "Resolved";

    private static final DateTimeFormatter ID_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final String EMAIL_REGEX = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    private final TicketRepository ticketRepository;
    private final TicketClassifier ticketClassifier;
    private final PriorityService priorityService;

    public TicketService(
            TicketRepository ticketRepository,
            TicketClassifier ticketClassifier,
            PriorityService priorityService) {
        this.ticketRepository = ticketRepository;
        this.ticketClassifier = ticketClassifier;
        this.priorityService = priorityService;
    }

    public Ticket createTicket(TicketRequest request) {
        validateTicketRequest(request);

        String subject = request.getSubject().trim();
        String description = request.getDescription().trim();

        String category = ticketClassifier.classify(subject, description);
        String department = ticketClassifier.assignDepartment(category);
        String priority = priorityService.calculatePriority(subject, description);

        Ticket ticket = new Ticket();
        ticket.setTicketId(generateUniqueTicketId());
        ticket.setCustomerName(request.getCustomerName().trim());
        ticket.setCustomerEmail(request.getCustomerEmail().trim());
        ticket.setSubject(subject);
        ticket.setDescription(description);
        ticket.setCategory(category);
        ticket.setDepartment(department);
        ticket.setPriority(priority);
        ticket.setStatus(STATUS_OPEN);
        ticket.setCreatedAt(LocalDateTime.now());

        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public List<Ticket> getAllTickets(String category, String priority, String status, String keyword) {
        boolean hasFilters = hasValue(category) || hasValue(priority) || hasValue(status) || hasValue(keyword);
        if (!hasFilters) {
            return ticketRepository.findAllByOrderByCreatedAtDesc();
        }
        return ticketRepository.searchAndFilterTickets(
                trimOrNull(keyword),
                trimOrNull(category),
                trimOrNull(priority),
                trimOrNull(status)
        );
    }

    @Transactional(readOnly = true)
    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
    }

    public Ticket updateTicketStatus(Long id, String status) {
        Ticket ticket = getTicketById(id);
        String normalizedStatus = normalizeStatus(status);
        ticket.setStatus(normalizedStatus);
        return ticketRepository.save(ticket);
    }

    public void deleteTicket(Long id) {
        Ticket ticket = getTicketById(id);
        ticketRepository.delete(ticket);
    }

    @Transactional(readOnly = true)
    public List<Ticket> searchTickets(String keyword, String category, String priority, String status) {
        return ticketRepository.searchAndFilterTickets(
                trimOrNull(keyword),
                trimOrNull(category),
                trimOrNull(priority),
                trimOrNull(status)
        );
    }

    @Transactional(readOnly = true)
    public TicketStatsResponse getTicketStats() {
        List<Ticket> allTickets = ticketRepository.findAllByOrderByCreatedAtDesc();

        Map<String, Long> categoryStats = new LinkedHashMap<>();
        categoryStats.put(TicketClassifier.CATEGORY_TECHNICAL, 0L);
        categoryStats.put(TicketClassifier.CATEGORY_BILLING, 0L);
        categoryStats.put(TicketClassifier.CATEGORY_ACCOUNT, 0L);
        categoryStats.put(TicketClassifier.CATEGORY_SERVICE, 0L);

        Map<String, Long> priorityStats = new LinkedHashMap<>();
        priorityStats.put(PriorityService.PRIORITY_CRITICAL, 0L);
        priorityStats.put(PriorityService.PRIORITY_HIGH, 0L);
        priorityStats.put(PriorityService.PRIORITY_MEDIUM, 0L);
        priorityStats.put(PriorityService.PRIORITY_LOW, 0L);

        Map<String, Long> statusStats = new LinkedHashMap<>();
        statusStats.put(STATUS_OPEN, 0L);
        statusStats.put(STATUS_IN_PROGRESS, 0L);
        statusStats.put(STATUS_RESOLVED, 0L);

        Map<String, Long> departmentStats = new LinkedHashMap<>();
        departmentStats.put("Technical Support", 0L);
        departmentStats.put("Finance Support", 0L);
        departmentStats.put("Account Support", 0L);
        departmentStats.put("Customer Service", 0L);

        for (Ticket ticket : allTickets) {
            incrementCount(categoryStats, ticket.getCategory());
            incrementCount(priorityStats, ticket.getPriority());
            incrementCount(statusStats, ticket.getStatus());
            incrementCount(departmentStats, ticket.getDepartment());
        }

        TicketStatsResponse stats = new TicketStatsResponse();
        stats.setTotalTickets(allTickets.size());
        stats.setOpenTickets(statusStats.getOrDefault(STATUS_OPEN, 0L));
        stats.setInProgressTickets(statusStats.getOrDefault(STATUS_IN_PROGRESS, 0L));
        stats.setResolvedTickets(statusStats.getOrDefault(STATUS_RESOLVED, 0L));
        stats.setHighPriorityTickets(
                priorityStats.getOrDefault(PriorityService.PRIORITY_HIGH, 0L)
                        + priorityStats.getOrDefault(PriorityService.PRIORITY_CRITICAL, 0L)
        );
        stats.setCategoryStats(categoryStats);
        stats.setPriorityStats(priorityStats);
        stats.setStatusStats(statusStats);
        stats.setDepartmentStats(departmentStats);
        stats.setRecentTickets(allTickets.stream().limit(5).toList());

        return stats;
    }

    private void validateTicketRequest(TicketRequest request) {
        if (request == null) {
            throw new InvalidTicketException("Ticket request cannot be null");
        }
        if (!hasValue(request.getCustomerName()) || request.getCustomerName().trim().length() < 2) {
            throw new InvalidTicketException("Customer name must be at least 2 characters");
        }
        if (!hasValue(request.getCustomerEmail()) || !request.getCustomerEmail().trim().matches(EMAIL_REGEX)) {
            throw new InvalidTicketException("A valid customer email is required");
        }
        if (!hasValue(request.getSubject()) || request.getSubject().trim().length() < 3) {
            throw new InvalidTicketException("Ticket subject must be at least 3 characters");
        }
        if (!hasValue(request.getDescription()) || request.getDescription().trim().length() < 5) {
            throw new InvalidTicketException("Ticket description must be at least 5 characters");
        }
    }

    private String normalizeStatus(String status) {
        if (!hasValue(status)) {
            throw new InvalidTicketException("Ticket status is required");
        }
        String cleaned = status.trim().toLowerCase(Locale.ROOT);
        return switch (cleaned) {
            case "open" -> STATUS_OPEN;
            case "in progress", "in_progress", "in-progress" -> STATUS_IN_PROGRESS;
            case "resolved" -> STATUS_RESOLVED;
            default -> throw new InvalidTicketException(
                    "Invalid ticket status '" + status + "'. Allowed values: Open, In Progress, Resolved");
        };
    }

    private String generateUniqueTicketId() {
        String datePart = LocalDate.now().format(ID_DATE_FORMAT);
        String candidate;
        do {
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase(Locale.ROOT);
            candidate = "TKT-" + datePart + "-" + suffix;
        } while (ticketRepository.findByTicketId(candidate).isPresent());
        return candidate;
    }

    private void incrementCount(Map<String, Long> map, String key) {
        if (key != null && !key.isBlank()) {
            map.put(key, map.getOrDefault(key, 0L) + 1L);
        }
    }

    private boolean hasValue(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String trimOrNull(String value) {
        return hasValue(value) ? value.trim() : null;
    }
}
