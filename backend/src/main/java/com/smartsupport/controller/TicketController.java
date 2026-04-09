package com.smartsupport.controller;

import com.smartsupport.dto.request.MessageRequest;
import com.smartsupport.dto.request.TicketRequest;
import com.smartsupport.dto.response.MessageResponse;
import com.smartsupport.dto.response.TicketResponse;
import com.smartsupport.entity.*;
import com.smartsupport.service.MessageService;
import com.smartsupport.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService  ticketService;
    private final MessageService messageService;

    public TicketController(TicketService ticketService, MessageService messageService) {
        this.ticketService  = ticketService;
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody TicketRequest request,
                                                  @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ticketService.create(request, currentUser));
    }

    @GetMapping
    public ResponseEntity<Page<TicketResponse>> getTickets(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User currentUser) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<TicketResponse> tickets;
        if (currentUser.getRole() == Role.CLIENT) {
            tickets = ticketService.getTicketsByClient(currentUser, status, pageable);
        } else if (currentUser.getRole() == Role.AGENT) {
            tickets = ticketService.getTicketsByAgent(currentUser, status, pageable);
        } else {
            tickets = ticketService.getAllTickets(status, priority, keyword, pageable);
        }
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/stats/today")
    public ResponseEntity<java.util.Map<String, Object>> getTodayStats() {
        return ResponseEntity.ok(ticketService.getTodayStats());
    }

    @GetMapping("/open")
    public ResponseEntity<Page<TicketResponse>> getOpenTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ticketService.getOpenTickets(pageable));
    }

    @GetMapping("/all")
    public ResponseEntity<Page<TicketResponse>> getAllTickets(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ticketService.getAllTickets(status, priority, keyword, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getById(@PathVariable Long id,
                                                   @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ticketService.getById(id, currentUser));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TicketResponse> updateStatus(@PathVariable Long id,
                                                        @RequestParam TicketStatus status,
                                                        @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ticketService.updateStatus(id, status, currentUser));
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<TicketResponse> assignAgent(@PathVariable Long id,
                                                       @RequestParam Long agentId,
                                                       @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ticketService.assignAgent(id, agentId, currentUser));
    }

    @PatchMapping("/{id}/priority")
    public ResponseEntity<TicketResponse> updatePriority(@PathVariable Long id,
                                                          @RequestParam Priority priority,
                                                          @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ticketService.updatePriority(id, priority, currentUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @AuthenticationPrincipal User currentUser) {
        ticketService.delete(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{ticketId}/messages")
    public ResponseEntity<?> getMessages(@PathVariable Long ticketId) {
        return ResponseEntity.ok(messageService.getMessagesByTicket(ticketId));
    }

    @PostMapping("/{ticketId}/messages")
    public ResponseEntity<MessageResponse> addMessage(@PathVariable Long ticketId,
                                                       @Valid @RequestBody MessageRequest request,
                                                       @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.addMessage(ticketId, request, currentUser));
    }

    @PostMapping("/{ticketId}/ai-response")
    public ResponseEntity<MessageResponse> requestAIResponse(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ticketService.requestAIResponse(ticketId));
    }
}
