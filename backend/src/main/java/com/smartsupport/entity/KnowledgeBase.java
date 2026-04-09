package com.smartsupport.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "knowledge_base")
public class KnowledgeBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    private String category;

    private String tags;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── Constructors ──────────────────────────────────────────────────────────

    public KnowledgeBase() {}

    private KnowledgeBase(Builder b) {
        this.id        = b.id;
        this.title     = b.title;
        this.content   = b.content;
        this.category  = b.category;
        this.tags      = b.tags;
        this.active    = b.active;
        this.createdAt = b.createdAt;
        this.updatedAt = b.updatedAt;
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()                                { return id; }
    public void setId(Long id)                         { this.id = id; }

    public String getTitle()                           { return title; }
    public void setTitle(String title)                 { this.title = title; }

    public String getContent()                         { return content; }
    public void setContent(String content)             { this.content = content; }

    public String getCategory()                        { return category; }
    public void setCategory(String category)           { this.category = category; }

    public String getTags()                            { return tags; }
    public void setTags(String tags)                   { this.tags = tags; }

    public boolean isActive()                          { return active; }
    public void setActive(boolean active)              { this.active = active; }

    public LocalDateTime getCreatedAt()                { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)  { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt()                { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)  { this.updatedAt = updatedAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private Long id;
        private String title;
        private String content;
        private String category;
        private String tags;
        private boolean active          = true;
        private LocalDateTime createdAt = LocalDateTime.now();
        private LocalDateTime updatedAt;

        private Builder() {}

        public Builder id(Long id)                         { this.id = id; return this; }
        public Builder title(String title)                 { this.title = title; return this; }
        public Builder content(String content)             { this.content = content; return this; }
        public Builder category(String category)           { this.category = category; return this; }
        public Builder tags(String tags)                   { this.tags = tags; return this; }
        public Builder active(boolean active)              { this.active = active; return this; }
        public Builder createdAt(LocalDateTime createdAt)  { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt)  { this.updatedAt = updatedAt; return this; }

        public KnowledgeBase build() { return new KnowledgeBase(this); }
    }
}
