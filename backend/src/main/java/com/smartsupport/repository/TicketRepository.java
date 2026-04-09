package com.smartsupport.repository;

import com.smartsupport.entity.Priority;
import com.smartsupport.entity.Ticket;
import com.smartsupport.entity.TicketStatus;
import com.smartsupport.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Client queries
    Page<Ticket> findByClient(User client, Pageable pageable);
    List<Ticket> findByClient(User client);

    // Agent queries
    Page<Ticket> findByAssignedAgent(User agent, Pageable pageable);
    List<Ticket> findByAssignedAgent(User agent);

    // Status queries
    List<Ticket> findByStatus(TicketStatus status);
    Page<Ticket> findByStatus(TicketStatus status, Pageable pageable);
    long countByStatus(TicketStatus status);

    // Priority queries
    List<Ticket> findByPriority(Priority priority);
    long countByPriority(Priority priority);

    // Combined filters
    Page<Ticket> findByClientAndStatus(User client, TicketStatus status, Pageable pageable);
    Page<Ticket> findByAssignedAgentAndStatus(User agent, TicketStatus status, Pageable pageable);

    // Statistics
    long countByClientId(Long clientId);
    long countByAssignedAgentId(Long agentId);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.createdAt >= :since")
    long countTicketsSince(@Param("since") LocalDateTime since);

    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    long countByStatusAndCreatedAtBetween(TicketStatus status, LocalDateTime start, LocalDateTime end);

    @Query("SELECT t.status, COUNT(t) FROM Ticket t GROUP BY t.status")
    List<Object[]> countByStatusGrouped();

    @Query("SELECT t.priority, COUNT(t) FROM Ticket t GROUP BY t.priority")
    List<Object[]> countByPriorityGrouped();

    @Query("SELECT DATE(t.createdAt), COUNT(t) FROM Ticket t WHERE t.createdAt >= :since GROUP BY DATE(t.createdAt) ORDER BY DATE(t.createdAt)")
    List<Object[]> countTicketsPerDaySince(@Param("since") LocalDateTime since);

    // Search
    @Query("SELECT t FROM Ticket t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:clientId IS NULL OR t.client.id = :clientId) AND " +
           "(:agentId IS NULL OR t.assignedAgent.id = :agentId) AND " +
           "(:keyword IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Ticket> searchTickets(
            @Param("status") TicketStatus status,
            @Param("priority") Priority priority,
            @Param("clientId") Long clientId,
            @Param("agentId") Long agentId,
            @Param("keyword") String keyword,
            Pageable pageable);
}
