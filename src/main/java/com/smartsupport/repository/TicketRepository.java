package com.smartsupport.repository;

import com.smartsupport.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findAllByOrderByCreatedAtDesc();

    List<Ticket> findTop5ByOrderByCreatedAtDesc();

    Optional<Ticket> findByTicketId(String ticketId);

    @Query("""
            SELECT t FROM Ticket t
            WHERE (:keyword IS NULL OR :keyword = '' OR
                   LOWER(t.ticketId) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(t.customerName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(t.customerEmail) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(t.subject) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(t.department) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:category IS NULL OR :category = '' OR LOWER(t.category) = LOWER(:category))
              AND (:priority IS NULL OR :priority = '' OR LOWER(t.priority) = LOWER(:priority))
              AND (:status IS NULL OR :status = '' OR LOWER(t.status) = LOWER(:status))
            ORDER BY t.createdAt DESC
            """)
    List<Ticket> searchAndFilterTickets(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("priority") String priority,
            @Param("status") String status);
}
