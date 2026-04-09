package com.smartsupport.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // ── Constructors ──────────────────────────────────────────────────────────

    public Category() {}

    private Category(Builder b) {
        this.id          = b.id;
        this.name        = b.name;
        this.description = b.description;
        this.createdAt   = b.createdAt;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()                                { return id; }
    public void setId(Long id)                         { this.id = id; }

    public String getName()                            { return name; }
    public void setName(String name)                   { this.name = name; }

    public String getDescription()                     { return description; }
    public void setDescription(String description)     { this.description = description; }

    public LocalDateTime getCreatedAt()                { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)  { this.createdAt = createdAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private Long id;
        private String name;
        private String description;
        private LocalDateTime createdAt = LocalDateTime.now();

        private Builder() {}

        public Builder id(Long id)                         { this.id = id; return this; }
        public Builder name(String name)                   { this.name = name; return this; }
        public Builder description(String description)     { this.description = description; return this; }
        public Builder createdAt(LocalDateTime createdAt)  { this.createdAt = createdAt; return this; }

        public Category build() { return new Category(this); }
    }
}
