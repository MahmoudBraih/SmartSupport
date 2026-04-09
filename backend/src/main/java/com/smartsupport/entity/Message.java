package com.smartsupport.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    private User sender;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_ai_response")
    private boolean aiResponse = false;

    @Column(name = "is_internal")
    private boolean internal = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // ── Constructors ──────────────────────────────────────────────────────────

    public Message() {}

    private Message(Builder b) {
        this.id         = b.id;
        this.ticket     = b.ticket;
        this.sender     = b.sender;
        this.content    = b.content;
        this.aiResponse = b.aiResponse;
        this.internal   = b.internal;
        this.createdAt  = b.createdAt;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()                                { return id; }
    public void setId(Long id)                         { this.id = id; }

    public Ticket getTicket()                          { return ticket; }
    public void setTicket(Ticket ticket)               { this.ticket = ticket; }

    public User getSender()                            { return sender; }
    public void setSender(User sender)                 { this.sender = sender; }

    public String getContent()                         { return content; }
    public void setContent(String content)             { this.content = content; }

    public boolean isAiResponse()                      { return aiResponse; }
    public void setAiResponse(boolean aiResponse)      { this.aiResponse = aiResponse; }

    public boolean isInternal()                        { return internal; }
    public void setInternal(boolean internal)          { this.internal = internal; }

    public LocalDateTime getCreatedAt()                { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)  { this.createdAt = createdAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private Long id;
        private Ticket ticket;
        private User sender;
        private String content;
        private boolean aiResponse  = false;
        private boolean internal    = false;
        private LocalDateTime createdAt = LocalDateTime.now();

        private Builder() {}

        public Builder id(Long id)                           { this.id = id; return this; }
        public Builder ticket(Ticket ticket)                 { this.ticket = ticket; return this; }
        public Builder sender(User sender)                   { this.sender = sender; return this; }
        public Builder content(String content)               { this.content = content; return this; }
        public Builder aiResponse(boolean aiResponse)        { this.aiResponse = aiResponse; return this; }
        public Builder internal(boolean internal)            { this.internal = internal; return this; }
        public Builder createdAt(LocalDateTime createdAt)    { this.createdAt = createdAt; return this; }

        public Message build() { return new Message(this); }
    }
}
