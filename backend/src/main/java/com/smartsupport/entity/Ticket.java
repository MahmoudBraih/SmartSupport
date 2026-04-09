package com.smartsupport.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status = TicketStatus.OUVERT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.MOYENNE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_agent_id")
    private User assignedAgent;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Message> messages = new ArrayList<>();

    @Column(name = "ai_handled")
    private boolean aiHandled = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Ticket() {}

    private Ticket(Builder b) {
        this.id            = b.id;
        this.title         = b.title;
        this.description   = b.description;
        this.status        = b.status;
        this.priority      = b.priority;
        this.category      = b.category;
        this.client        = b.client;
        this.assignedAgent = b.assignedAgent;
        this.messages      = b.messages;
        this.aiHandled     = b.aiHandled;
        this.createdAt     = b.createdAt;
        this.updatedAt     = b.updatedAt;
        this.resolvedAt    = b.resolvedAt;
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.status == TicketStatus.RESOLU && this.resolvedAt == null) {
            this.resolvedAt = LocalDateTime.now();
        }
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()                                  { return id; }
    public void setId(Long id)                           { this.id = id; }

    public String getTitle()                             { return title; }
    public void setTitle(String title)                   { this.title = title; }

    public String getDescription()                       { return description; }
    public void setDescription(String description)       { this.description = description; }

    public TicketStatus getStatus()                      { return status; }
    public void setStatus(TicketStatus status)           { this.status = status; }

    public Priority getPriority()                        { return priority; }
    public void setPriority(Priority priority)           { this.priority = priority; }

    public Category getCategory()                        { return category; }
    public void setCategory(Category category)           { this.category = category; }

    public User getClient()                              { return client; }
    public void setClient(User client)                   { this.client = client; }

    public User getAssignedAgent()                       { return assignedAgent; }
    public void setAssignedAgent(User assignedAgent)     { this.assignedAgent = assignedAgent; }

    public List<Message> getMessages()                   { return messages; }
    public void setMessages(List<Message> messages)      { this.messages = messages; }

    public boolean isAiHandled()                         { return aiHandled; }
    public void setAiHandled(boolean aiHandled)          { this.aiHandled = aiHandled; }

    public LocalDateTime getCreatedAt()                  { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)    { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt()                  { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)    { this.updatedAt = updatedAt; }

    public LocalDateTime getResolvedAt()                 { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt)  { this.resolvedAt = resolvedAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private Long id;
        private String title;
        private String description;
        private TicketStatus status     = TicketStatus.OUVERT;
        private Priority priority       = Priority.MOYENNE;
        private Category category;
        private User client;
        private User assignedAgent;
        private List<Message> messages  = new ArrayList<>();
        private boolean aiHandled       = false;
        private LocalDateTime createdAt = LocalDateTime.now();
        private LocalDateTime updatedAt;
        private LocalDateTime resolvedAt;

        private Builder() {}

        public Builder id(Long id)                             { this.id = id; return this; }
        public Builder title(String title)                     { this.title = title; return this; }
        public Builder description(String description)         { this.description = description; return this; }
        public Builder status(TicketStatus status)             { this.status = status; return this; }
        public Builder priority(Priority priority)             { this.priority = priority; return this; }
        public Builder category(Category category)             { this.category = category; return this; }
        public Builder client(User client)                     { this.client = client; return this; }
        public Builder assignedAgent(User assignedAgent)       { this.assignedAgent = assignedAgent; return this; }
        public Builder messages(List<Message> messages)        { this.messages = messages; return this; }
        public Builder aiHandled(boolean aiHandled)            { this.aiHandled = aiHandled; return this; }
        public Builder createdAt(LocalDateTime createdAt)      { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt)      { this.updatedAt = updatedAt; return this; }
        public Builder resolvedAt(LocalDateTime resolvedAt)    { this.resolvedAt = resolvedAt; return this; }

        public Ticket build() { return new Ticket(this); }
    }
}
