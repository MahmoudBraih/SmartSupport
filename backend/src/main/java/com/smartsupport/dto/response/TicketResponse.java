package com.smartsupport.dto.response;

import com.smartsupport.entity.Priority;
import com.smartsupport.entity.TicketStatus;

import java.time.LocalDateTime;
import java.util.List;

public class TicketResponse {

    private Long id;
    private String title;
    private String description;
    private TicketStatus status;
    private Priority priority;
    private String categoryName;
    private Long categoryId;
    private Long clientId;
    private String clientName;
    private String clientEmail;
    private Long assignedAgentId;
    private String assignedAgentName;
    private boolean aiHandled;
    private long messageCount;
    private List<MessageResponse> messages;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;

    public TicketResponse() {}

    private TicketResponse(Builder b) {
        this.id                = b.id;
        this.title             = b.title;
        this.description       = b.description;
        this.status            = b.status;
        this.priority          = b.priority;
        this.categoryName      = b.categoryName;
        this.categoryId        = b.categoryId;
        this.clientId          = b.clientId;
        this.clientName        = b.clientName;
        this.clientEmail       = b.clientEmail;
        this.assignedAgentId   = b.assignedAgentId;
        this.assignedAgentName = b.assignedAgentName;
        this.aiHandled         = b.aiHandled;
        this.messageCount      = b.messageCount;
        this.messages          = b.messages;
        this.createdAt         = b.createdAt;
        this.updatedAt         = b.updatedAt;
        this.resolvedAt        = b.resolvedAt;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()                                        { return id; }
    public void setId(Long id)                                 { this.id = id; }

    public String getTitle()                                   { return title; }
    public void setTitle(String title)                         { this.title = title; }

    public String getDescription()                             { return description; }
    public void setDescription(String description)             { this.description = description; }

    public TicketStatus getStatus()                            { return status; }
    public void setStatus(TicketStatus status)                 { this.status = status; }

    public Priority getPriority()                              { return priority; }
    public void setPriority(Priority priority)                 { this.priority = priority; }

    public String getCategoryName()                            { return categoryName; }
    public void setCategoryName(String categoryName)           { this.categoryName = categoryName; }

    public Long getCategoryId()                                { return categoryId; }
    public void setCategoryId(Long categoryId)                 { this.categoryId = categoryId; }

    public Long getClientId()                                  { return clientId; }
    public void setClientId(Long clientId)                     { this.clientId = clientId; }

    public String getClientName()                              { return clientName; }
    public void setClientName(String clientName)               { this.clientName = clientName; }

    public String getClientEmail()                             { return clientEmail; }
    public void setClientEmail(String clientEmail)             { this.clientEmail = clientEmail; }

    public Long getAssignedAgentId()                           { return assignedAgentId; }
    public void setAssignedAgentId(Long assignedAgentId)       { this.assignedAgentId = assignedAgentId; }

    public String getAssignedAgentName()                       { return assignedAgentName; }
    public void setAssignedAgentName(String assignedAgentName) { this.assignedAgentName = assignedAgentName; }

    public boolean isAiHandled()                               { return aiHandled; }
    public void setAiHandled(boolean aiHandled)                { this.aiHandled = aiHandled; }

    public long getMessageCount()                              { return messageCount; }
    public void setMessageCount(long messageCount)             { this.messageCount = messageCount; }

    public List<MessageResponse> getMessages()                 { return messages; }
    public void setMessages(List<MessageResponse> messages)    { this.messages = messages; }

    public LocalDateTime getCreatedAt()                        { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)          { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt()                        { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)          { this.updatedAt = updatedAt; }

    public LocalDateTime getResolvedAt()                       { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt)        { this.resolvedAt = resolvedAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private Long id;
        private String title;
        private String description;
        private TicketStatus status;
        private Priority priority;
        private String categoryName;
        private Long categoryId;
        private Long clientId;
        private String clientName;
        private String clientEmail;
        private Long assignedAgentId;
        private String assignedAgentName;
        private boolean aiHandled;
        private long messageCount;
        private List<MessageResponse> messages;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime resolvedAt;

        private Builder() {}

        public Builder id(Long id)                                       { this.id = id; return this; }
        public Builder title(String title)                               { this.title = title; return this; }
        public Builder description(String description)                   { this.description = description; return this; }
        public Builder status(TicketStatus status)                       { this.status = status; return this; }
        public Builder priority(Priority priority)                       { this.priority = priority; return this; }
        public Builder categoryName(String categoryName)                 { this.categoryName = categoryName; return this; }
        public Builder categoryId(Long categoryId)                       { this.categoryId = categoryId; return this; }
        public Builder clientId(Long clientId)                           { this.clientId = clientId; return this; }
        public Builder clientName(String clientName)                     { this.clientName = clientName; return this; }
        public Builder clientEmail(String clientEmail)                   { this.clientEmail = clientEmail; return this; }
        public Builder assignedAgentId(Long assignedAgentId)             { this.assignedAgentId = assignedAgentId; return this; }
        public Builder assignedAgentName(String assignedAgentName)       { this.assignedAgentName = assignedAgentName; return this; }
        public Builder aiHandled(boolean aiHandled)                      { this.aiHandled = aiHandled; return this; }
        public Builder messageCount(long messageCount)                   { this.messageCount = messageCount; return this; }
        public Builder messages(List<MessageResponse> messages)          { this.messages = messages; return this; }
        public Builder createdAt(LocalDateTime createdAt)                { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt)                { this.updatedAt = updatedAt; return this; }
        public Builder resolvedAt(LocalDateTime resolvedAt)              { this.resolvedAt = resolvedAt; return this; }

        public TicketResponse build() { return new TicketResponse(this); }
    }
}
