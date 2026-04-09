package com.smartsupport.dto.request;

import com.smartsupport.entity.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TicketRequest {

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    @NotNull(message = "La priorité est obligatoire")
    private Priority priority;

    private Long categoryId;

    public TicketRequest() {}

    public String getTitle()                       { return title; }
    public void setTitle(String title)             { this.title = title; }

    public String getDescription()                 { return description; }
    public void setDescription(String description) { this.description = description; }

    public Priority getPriority()                  { return priority; }
    public void setPriority(Priority priority)     { this.priority = priority; }

    public Long getCategoryId()                    { return categoryId; }
    public void setCategoryId(Long categoryId)     { this.categoryId = categoryId; }
}
