package com.smartsupport.service;

import com.smartsupport.dto.TicketRequest;
import com.smartsupport.dto.TicketStatsResponse;
import com.smartsupport.entity.Ticket;
import com.smartsupport.exception.InvalidTicketException;
import com.smartsupport.exception.ResourceNotFoundException;
import com.smartsupport.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Spy
    private TicketClassifier ticketClassifier = new TicketClassifier();

    @Spy
    private PriorityService priorityService = new PriorityService();

    @InjectMocks
    private TicketService ticketService;

    @Test
    void shouldCreateAndClassifyTicketSuccessfully() {
        TicketRequest request = new TicketRequest(
                "Priya Nair",
                "priya@example.com",
                "Payment failure on invoice",
                "Money was deducted but transaction failed."
        );

        when(ticketRepository.findByTicketId(anyString())).thenReturn(Optional.empty());
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        Ticket created = ticketService.createTicket(request);

        assertNotNull(created.getId());
        assertTrue(created.getTicketId().startsWith("TKT-"));
        assertEquals("Billing", created.getCategory());
        assertEquals("Finance Support", created.getDepartment());
        assertEquals("High", created.getPriority());
        assertEquals("Open", created.getStatus());
        assertNotNull(created.getCreatedAt());
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    void shouldThrowInvalidTicketExceptionForBadInput() {
        TicketRequest invalidRequest = new TicketRequest("", "invalid-email", "Hi", "No");
        assertThrows(InvalidTicketException.class, () -> ticketService.createTicket(invalidRequest));
    }

    @Test
    void shouldRetrieveTicketById() {
        Ticket ticket = buildSampleTicket(10L, "TKT-20261202-AA11", "Technical", "Technical Support", "High", "Open");
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(ticket));

        Ticket found = ticketService.getTicketById(10L);

        assertEquals("TKT-20261202-AA11", found.getTicketId());
        assertEquals("Technical", found.getCategory());
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenTicketMissing() {
        when(ticketRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ticketService.getTicketById(999L));
    }

    @Test
    void shouldUpdateTicketStatusSuccessfully() {
        Ticket ticket = buildSampleTicket(1L, "TKT-20261202-BB22", "Account", "Account Support", "Medium", "Open");
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Ticket updated = ticketService.updateTicketStatus(1L, "In Progress");

        assertEquals("In Progress", updated.getStatus());
        verify(ticketRepository).save(ticket);
    }

    @Test
    void shouldRejectInvalidTicketStatus() {
        Ticket ticket = buildSampleTicket(1L, "TKT-20261202-BB22", "Account", "Account Support", "Medium", "Open");
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        assertThrows(InvalidTicketException.class, () -> ticketService.updateTicketStatus(1L, "Archived"));
    }

    @Test
    void shouldDeleteTicketSuccessfully() {
        Ticket ticket = buildSampleTicket(5L, "TKT-20261202-CC33", "Service", "Customer Service", "Low", "Resolved");
        when(ticketRepository.findById(5L)).thenReturn(Optional.of(ticket));

        ticketService.deleteTicket(5L);

        verify(ticketRepository).delete(ticket);
    }

    @Test
    void shouldCalculateDashboardStats() {
        Ticket t1 = buildSampleTicket(1L, "TKT-1", "Technical", "Technical Support", "Critical", "Open");
        Ticket t2 = buildSampleTicket(2L, "TKT-2", "Billing", "Finance Support", "High", "In Progress");
        Ticket t3 = buildSampleTicket(3L, "TKT-3", "Account", "Account Support", "Low", "Resolved");

        when(ticketRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(t1, t2, t3));

        TicketStatsResponse stats = ticketService.getTicketStats();

        assertEquals(3L, stats.getTotalTickets());
        assertEquals(1L, stats.getOpenTickets());
        assertEquals(1L, stats.getInProgressTickets());
        assertEquals(1L, stats.getResolvedTickets());
        assertEquals(2L, stats.getHighPriorityTickets());
        assertEquals(1L, stats.getCategoryStats().get("Technical"));
        assertEquals(1L, stats.getDepartmentStats().get("Finance Support"));
    }

    private Ticket buildSampleTicket(
            Long id, String ticketId, String category, String department, String priority, String status) {
        Ticket ticket = new Ticket();
        ticket.setId(id);
        ticket.setTicketId(ticketId);
        ticket.setCustomerName("Test User");
        ticket.setCustomerEmail("test@example.com");
        ticket.setSubject("Sample Subject");
        ticket.setDescription("Sample detailed description");
        ticket.setCategory(category);
        ticket.setDepartment(department);
        ticket.setPriority(priority);
        ticket.setStatus(status);
        ticket.setCreatedAt(LocalDateTime.now());
        return ticket;
    }
}
