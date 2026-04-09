package com.smartsupport.dto.request;

import jakarta.validation.constraints.NotBlank;

public class MessageRequest {

    @NotBlank(message = "Le contenu du message est obligatoire")
    private String content;

    private boolean internal = false;

    public MessageRequest() {}

    public String getContent()                 { return content; }
    public void setContent(String content)     { this.content = content; }

    public boolean isInternal()                { return internal; }
    public void setInternal(boolean internal)  { this.internal = internal; }
}
