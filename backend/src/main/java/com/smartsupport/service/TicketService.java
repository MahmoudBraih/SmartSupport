package com.smartsupport.service;

import com.smartsupport.dto.request.TicketRequest;
import com.smartsupport.dto.response.MessageResponse;
import com.smartsupport.dto.response.TicketResponse;
import com.smartsupport.entity.*;
import com.smartsupport.exception.ResourceNotFoundException;
import com.smartsupport.repository.MessageRepository;
import com.smartsupport.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);

    private static final String N8N_WEBHOOK_URL = "http://localhost:5678/webhook/nouveau-ticket";

    private final TicketRepository  ticketRepository;
    private final MessageRepository messageRepository;
    private final CategoryService   categoryService;
    private final UserService       userService;
    private final MessageService    messageService;
    private final AIService         aiService;
    private final RestTemplate      restTemplate;

    public TicketService(TicketRepository ticketRepository,
                         MessageRepository messageRepository,
                         CategoryService categoryService,
                         UserService userService,
                         MessageService messageService,
                         AIService aiService,
                         RestTemplate restTemplate) {
        this.ticketRepository  = ticketRepository;
        this.messageRepository = messageRepository;
        this.categoryService   = categoryService;
        this.userService       = userService;
        this.messageService    = messageService;
        this.aiService         = aiService;
        this.restTemplate      = restTemplate;
    }

    @Transactional
    public TicketResponse create(TicketRequest request, User client) {
        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryService.getById(request.getCategoryId());
        }
        Ticket ticket = Ticket.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .status(TicketStatus.OUVERT)
                .client(client)
                .category(category)
                .build();
        ticket = ticketRepository.save(ticket);

        if (request.getPriority() != Priority.URGENTE) {
            try {
                String aiResponse = aiService.generateTicketResponse(ticket);
                messageService.addAIMessage(ticket, aiResponse);
                ticket.setAiHandled(true);
                ticket.setStatus(TicketStatus.EN_COURS);
                ticketRepository.save(ticket);
                log.info("AI auto-responded to ticket #{}", ticket.getId());
            } catch (Exception e) {
                log.warn("AI response failed for ticket #{}: {}", ticket.getId(), e.getMessage());
            }
        }
        sendN8nWebhook(ticket);
        return toResponse(ticket, true);
    }

    @Async
    public void sendN8nWebhook(Ticket ticket) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, String> body = Map.of(
                    "priority",    ticket.getPriority().name().toLowerCase(),
                    "clientEmail", ticket.getClient() != null ? ticket.getClient().getEmail() : "",
                    "title",       ticket.getTitle()
            );
            restTemplate.postForObject(N8N_WEBHOOK_URL, new HttpEntity<>(body, headers), String.class);
            log.debug("Webhook n8n envoyé pour ticket #{}", ticket.getId());
        } catch (Exception e) {
            log.warn("Webhook n8n échoué pour ticket #{}: {}", ticket.getId(), e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public java.util.Map<String, Object> getTodayStats() {
        java.time.LocalDateTime startOfDay = java.time.LocalDate.now().atStartOfDay();
        java.time.LocalDateTime endOfDay   = startOfDay.plusDays(1);

        long total    = ticketRepository.countByCreatedAtBetween(startOfDay, endOfDay);
        long resolved = ticketRepository.countByStatusAndCreatedAtBetween(
                TicketStatus.RESOLU, startOfDay, endOfDay);
        long pending  = total - resolved;
        double resolutionRate = total > 0 ? Math.round((resolved * 100.0 / total) * 10) / 10.0 : 0.0;

        return java.util.Map.of(
                "total", total,
                "resolved", resolved,
                "pending", pending,
                "resolutionRate", resolutionRate,
                "date", java.time.LocalDate.now().toString()
        );
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getOpenTickets(Pageable pageable) {
        return ticketRepository.findByStatus(TicketStatus.OUVERT, pageable)
                .map(t -> toResponse(t, false));
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getAllTickets(TicketStatus status, Priority priority,
                                              String keyword, Pageable pageable) {
        return ticketRepository.searchTickets(status, priority, null, null, keyword, pageable)
                .map(t -> toResponse(t, false));
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getTicketsByClient(User client, TicketStatus status, Pageable pageable) {
        if (status != null) {
            return ticketRepository.findByClientAndStatus(client, status, pageable)
                    .map(t -> toResponse(t, false));
        }
        return ticketRepository.findByClient(client, pageable).map(t -> toResponse(t, false));
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getTicketsByAgent(User agent, TicketStatus status, Pageable pageable) {
        if (status != null) {
            return ticketRepository.findByAssignedAgentAndStatus(agent, status, pageable)
                    .map(t -> toResponse(t, false));
        }
        return ticketRepository.findByAssignedAgent(agent, pageable).map(t -> toResponse(t, false));
    }

    @Transactional(readOnly = true)
    public TicketResponse getById(Long id, User currentUser) {
        Ticket ticket = findById(id);
        checkAccess(ticket, currentUser);
        return toResponse(ticket, true);
    }

    @Transactional
    public TicketResponse updateStatus(Long id, TicketStatus newStatus, User currentUser) {
        Ticket ticket = findById(id);
        if (currentUser.getRole() == Role.CLIENT && currentUser.getId().equals(ticket.getClient().getId())) {
            if (newStatus != TicketStatus.FERME) {
                throw new AccessDeniedException("Les clients ne peuvent que fermer leurs tickets");
            }
        }
        ticket.setStatus(newStatus);
        return toResponse(ticketRepository.save(ticket), true);
    }

    @Transactional
    public TicketResponse assignAgent(Long ticketId, Long agentId, User currentUser) {
        Ticket ticket = findById(ticketId);
        User   agent  = userService.findById(agentId);
        if (agent.getRole() != Role.AGENT) {
            throw new IllegalArgumentException("L'utilisateur n'est pas un agent");
        }
        ticket.setAssignedAgent(agent);
        if (ticket.getStatus() == TicketStatus.OUVERT) {
            ticket.setStatus(TicketStatus.EN_COURS);
        }
        return toResponse(ticketRepository.save(ticket), true);
    }

    @Transactional
    public TicketResponse updatePriority(Long id, Priority priority, User currentUser) {
        Ticket ticket = findById(id);
        ticket.setPriority(priority);
        return toResponse(ticketRepository.save(ticket), true);
    }

    @Transactional
    public void delete(Long id, User currentUser) {
        Ticket ticket = findById(id);
        if (currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Seul un admin peut supprimer un ticket");
        }
        ticketRepository.delete(ticket);
    }

    @Transactional
    public MessageResponse requestAIResponse(Long ticketId) {
        Ticket ticket     = findById(ticketId);
        String aiResponse = aiService.generateTicketResponse(ticket);
        MessageResponse response = messageService.addAIMessage(ticket, aiResponse);
        if (!ticket.isAiHandled()) {
            ticket.setAiHandled(true);
            ticketRepository.save(ticket);
        }
        return response;
    }

    private Ticket findById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", id));
    }

    private void checkAccess(Ticket ticket, User user) {
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.AGENT) return;
        if (!ticket.getClient().getId().equals(user.getId())) {
            throw new AccessDeniedException("Accès refusé à ce ticket");
        }
    }

    public TicketResponse toResponse(Ticket ticket, boolean includeMessages) {
        List<MessageResponse> messages = null;
        if (includeMessages) {
            messages = messageRepository.findByTicketIdOrderByCreatedAtAsc(ticket.getId())
                    .stream().map(messageService::toResponse).toList();
        }
        return TicketResponse.builder()
                .id(ticket.getId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .categoryId(ticket.getCategory() != null ? ticket.getCategory().getId() : null)
                .categoryName(ticket.getCategory() != null ? ticket.getCategory().getName() : null)
                .clientId(ticket.getClient() != null ? ticket.getClient().getId() : null)
                .clientName(ticket.getClient() != null ? ticket.getClient().getName() : null)
                .clientEmail(ticket.getClient() != null ? ticket.getClient().getEmail() : null)
                .assignedAgentId(ticket.getAssignedAgent() != null ? ticket.getAssignedAgent().getId() : null)
                .assignedAgentName(ticket.getAssignedAgent() != null ? ticket.getAssignedAgent().getName() : null)
                .aiHandled(ticket.isAiHandled())
                .messageCount(messageRepository.countByTicketId(ticket.getId()))
                .messages(messages)
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .resolvedAt(ticket.getResolvedAt())
                .build();
    }
}
