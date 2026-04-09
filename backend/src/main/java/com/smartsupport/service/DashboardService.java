package com.smartsupport.service;

import com.smartsupport.dto.response.DashboardStats;
import com.smartsupport.entity.Priority;
import com.smartsupport.entity.Role;
import com.smartsupport.entity.TicketStatus;
import com.smartsupport.repository.MessageRepository;
import com.smartsupport.repository.TicketRepository;
import com.smartsupport.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final TicketRepository  ticketRepository;
    private final UserRepository    userRepository;
    private final MessageRepository messageRepository;

    public DashboardService(TicketRepository ticketRepository,
                            UserRepository userRepository,
                            MessageRepository messageRepository) {
        this.ticketRepository  = ticketRepository;
        this.userRepository    = userRepository;
        this.messageRepository = messageRepository;
    }

    public DashboardStats getStats() {
        LocalDateTime sevenDaysAgo  = LocalDateTime.now().minusDays(7);
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        byStatus.put("OUVERT",   ticketRepository.countByStatus(TicketStatus.OUVERT));
        byStatus.put("EN_COURS", ticketRepository.countByStatus(TicketStatus.EN_COURS));
        byStatus.put("RESOLU",   ticketRepository.countByStatus(TicketStatus.RESOLU));
        byStatus.put("FERME",    ticketRepository.countByStatus(TicketStatus.FERME));

        Map<String, Long> byPriority = new LinkedHashMap<>();
        byPriority.put("URGENTE", ticketRepository.countByPriority(Priority.URGENTE));
        byPriority.put("HAUTE",   ticketRepository.countByPriority(Priority.HAUTE));
        byPriority.put("MOYENNE", ticketRepository.countByPriority(Priority.MOYENNE));
        byPriority.put("FAIBLE",  ticketRepository.countByPriority(Priority.FAIBLE));

        List<Object[]> rawDaily = ticketRepository.countTicketsPerDaySince(sevenDaysAgo);
        List<DashboardStats.DailyCount> dailyCounts = rawDaily.stream()
                .map(row -> new DashboardStats.DailyCount(row[0].toString(), ((Number) row[1]).longValue()))
                .toList();

        return DashboardStats.builder()
                .totalTickets(ticketRepository.count())
                .openTickets(ticketRepository.countByStatus(TicketStatus.OUVERT))
                .inProgressTickets(ticketRepository.countByStatus(TicketStatus.EN_COURS))
                .resolvedTickets(ticketRepository.countByStatus(TicketStatus.RESOLU))
                .closedTickets(ticketRepository.countByStatus(TicketStatus.FERME))
                .urgentTickets(ticketRepository.countByPriority(Priority.URGENTE))
                .highTickets(ticketRepository.countByPriority(Priority.HAUTE))
                .mediumTickets(ticketRepository.countByPriority(Priority.MOYENNE))
                .lowTickets(ticketRepository.countByPriority(Priority.FAIBLE))
                .totalClients(userRepository.findByRole(Role.CLIENT).size())
                .totalAgents(userRepository.findByRole(Role.AGENT).size())
                .totalUsers(userRepository.count())
                .aiMessages(messageRepository.countByAiResponseTrue())
                .ticketsLast7Days(ticketRepository.countTicketsSince(sevenDaysAgo))
                .ticketsLast30Days(ticketRepository.countTicketsSince(thirtyDaysAgo))
                .ticketsByStatus(byStatus)
                .ticketsByPriority(byPriority)
                .ticketsPerDay(dailyCounts)
                .build();
    }
}
