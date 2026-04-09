package com.smartsupport.service;

import com.smartsupport.dto.request.MessageRequest;
import com.smartsupport.dto.response.MessageResponse;
import com.smartsupport.entity.Message;
import com.smartsupport.entity.Ticket;
import com.smartsupport.entity.User;
import com.smartsupport.exception.ResourceNotFoundException;
import com.smartsupport.repository.MessageRepository;
import com.smartsupport.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final TicketRepository  ticketRepository;

    public MessageService(MessageRepository messageRepository, TicketRepository ticketRepository) {
        this.messageRepository = messageRepository;
        this.ticketRepository  = ticketRepository;
    }

    public List<MessageResponse> getMessagesByTicket(Long ticketId) {
        return messageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public MessageResponse addMessage(Long ticketId, MessageRequest request, User sender) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", ticketId));
        Message message = Message.builder()
                .ticket(ticket)
                .sender(sender)
                .content(request.getContent())
                .internal(request.isInternal())
                .aiResponse(false)
                .build();
        return toResponse(messageRepository.save(message));
    }

    @Transactional
    public MessageResponse addAIMessage(Ticket ticket, String content) {
        Message message = Message.builder()
                .ticket(ticket)
                .sender(null)
                .content(content)
                .aiResponse(true)
                .internal(false)
                .build();
        return toResponse(messageRepository.save(message));
    }

    public MessageResponse toResponse(Message message) {
        String senderName = "SmartSupport AI";
        String senderRole = "AI";
        Long   senderId   = null;
        if (message.getSender() != null) {
            senderName = message.getSender().getName();
            senderRole = message.getSender().getRole().name();
            senderId   = message.getSender().getId();
        }
        return MessageResponse.builder()
                .id(message.getId())
                .ticketId(message.getTicket().getId())
                .senderId(senderId)
                .senderName(senderName)
                .senderRole(senderRole)
                .content(message.getContent())
                .aiResponse(message.isAiResponse())
                .internal(message.isInternal())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
