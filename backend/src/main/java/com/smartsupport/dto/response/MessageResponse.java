package com.smartsupport.dto.response;

import java.time.LocalDateTime;

public class MessageResponse {

    private Long id;
    private Long ticketId;
    private Long senderId;
    private String senderName;
    private String senderRole;
    private String content;
    private boolean aiResponse;
    private boolean internal;
    private LocalDateTime createdAt;

    public MessageResponse() {}

    private MessageResponse(Builder b) {
        this.id         = b.id;
        this.ticketId   = b.ticketId;
        this.senderId   = b.senderId;
        this.senderName = b.senderName;
        this.senderRole = b.senderRole;
        this.content    = b.content;
        this.aiResponse = b.aiResponse;
        this.internal   = b.internal;
        this.createdAt  = b.createdAt;
    }

    public Long getId()                                { return id; }
    public void setId(Long id)                         { this.id = id; }

    public Long getTicketId()                          { return ticketId; }
    public void setTicketId(Long ticketId)             { this.ticketId = ticketId; }

    public Long getSenderId()                          { return senderId; }
    public void setSenderId(Long senderId)             { this.senderId = senderId; }

    public String getSenderName()                      { return senderName; }
    public void setSenderName(String senderName)       { this.senderName = senderName; }

    public String getSenderRole()                      { return senderRole; }
    public void setSenderRole(String senderRole)       { this.senderRole = senderRole; }

    public String getContent()                         { return content; }
    public void setContent(String content)             { this.content = content; }

    public boolean isAiResponse()                      { return aiResponse; }
    public void setAiResponse(boolean aiResponse)      { this.aiResponse = aiResponse; }

    public boolean isInternal()                        { return internal; }
    public void setInternal(boolean internal)          { this.internal = internal; }

    public LocalDateTime getCreatedAt()                { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)  { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private Long id;
        private Long ticketId;
        private Long senderId;
        private String senderName;
        private String senderRole;
        private String content;
        private boolean aiResponse;
        private boolean internal;
        private LocalDateTime createdAt;

        private Builder() {}

        public Builder id(Long id)                           { this.id = id; return this; }
        public Builder ticketId(Long ticketId)               { this.ticketId = ticketId; return this; }
        public Builder senderId(Long senderId)               { this.senderId = senderId; return this; }
        public Builder senderName(String senderName)         { this.senderName = senderName; return this; }
        public Builder senderRole(String senderRole)         { this.senderRole = senderRole; return this; }
        public Builder content(String content)               { this.content = content; return this; }
        public Builder aiResponse(boolean aiResponse)        { this.aiResponse = aiResponse; return this; }
        public Builder internal(boolean internal)            { this.internal = internal; return this; }
        public Builder createdAt(LocalDateTime createdAt)    { this.createdAt = createdAt; return this; }

        public MessageResponse build() { return new MessageResponse(this); }
    }
}
