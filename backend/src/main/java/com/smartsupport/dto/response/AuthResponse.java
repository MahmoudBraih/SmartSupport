package com.smartsupport.dto.response;

import com.smartsupport.entity.Role;

public class AuthResponse {

    private String token;
    private String type = "Bearer";
    private Long id;
    private String name;
    private String email;
    private Role role;

    public AuthResponse() {}

    private AuthResponse(Builder b) {
        this.token = b.token;
        this.type  = b.type;
        this.id    = b.id;
        this.name  = b.name;
        this.email = b.email;
        this.role  = b.role;
    }

    public String getToken()               { return token; }
    public void setToken(String token)     { this.token = token; }

    public String getType()                { return type; }
    public void setType(String type)       { this.type = type; }

    public Long getId()                    { return id; }
    public void setId(Long id)             { this.id = id; }

    public String getName()                { return name; }
    public void setName(String name)       { this.name = name; }

    public String getEmail()               { return email; }
    public void setEmail(String email)     { this.email = email; }

    public Role getRole()                  { return role; }
    public void setRole(Role role)         { this.role = role; }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private String token;
        private String type = "Bearer";
        private Long id;
        private String name;
        private String email;
        private Role role;

        private Builder() {}

        public Builder token(String token)     { this.token = token; return this; }
        public Builder type(String type)       { this.type = type; return this; }
        public Builder id(Long id)             { this.id = id; return this; }
        public Builder name(String name)       { this.name = name; return this; }
        public Builder email(String email)     { this.email = email; return this; }
        public Builder role(Role role)         { this.role = role; return this; }

        public AuthResponse build() { return new AuthResponse(this); }
    }
}
