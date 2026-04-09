package com.smartsupport.dto.response;

import com.smartsupport.entity.Role;

import java.time.LocalDateTime;

public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;

    public UserResponse() {}

    private UserResponse(Builder b) {
        this.id        = b.id;
        this.name      = b.name;
        this.email     = b.email;
        this.role      = b.role;
        this.active    = b.active;
        this.createdAt = b.createdAt;
    }

    public Long getId()                                { return id; }
    public void setId(Long id)                         { this.id = id; }

    public String getName()                            { return name; }
    public void setName(String name)                   { this.name = name; }

    public String getEmail()                           { return email; }
    public void setEmail(String email)                 { this.email = email; }

    public Role getRole()                              { return role; }
    public void setRole(Role role)                     { this.role = role; }

    public boolean isActive()                          { return active; }
    public void setActive(boolean active)              { this.active = active; }

    public LocalDateTime getCreatedAt()                { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)  { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private Long id;
        private String name;
        private String email;
        private Role role;
        private boolean active;
        private LocalDateTime createdAt;

        private Builder() {}

        public Builder id(Long id)                         { this.id = id; return this; }
        public Builder name(String name)                   { this.name = name; return this; }
        public Builder email(String email)                 { this.email = email; return this; }
        public Builder role(Role role)                     { this.role = role; return this; }
        public Builder active(boolean active)              { this.active = active; return this; }
        public Builder createdAt(LocalDateTime createdAt)  { this.createdAt = createdAt; return this; }

        public UserResponse build() { return new UserResponse(this); }
    }
}
