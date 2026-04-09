package com.smartsupport.dto.request;

import jakarta.validation.constraints.NotBlank;

public class KnowledgeBaseRequest {

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    @NotBlank(message = "Le contenu est obligatoire")
    private String content;

    private String category;
    private String tags;
    private boolean active = true;

    public KnowledgeBaseRequest() {}

    public String getTitle()                   { return title; }
    public void setTitle(String title)         { this.title = title; }

    public String getContent()                 { return content; }
    public void setContent(String content)     { this.content = content; }

    public String getCategory()                { return category; }
    public void setCategory(String category)   { this.category = category; }

    public String getTags()                    { return tags; }
    public void setTags(String tags)           { this.tags = tags; }

    public boolean isActive()                  { return active; }
    public void setActive(boolean active)      { this.active = active; }
}
