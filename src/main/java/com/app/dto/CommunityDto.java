package com.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

// Wire format for a Community, including validation rules for its name/displayname/description.

@Data
public class CommunityDto {
    private UUID id;
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Community name must contain only letters, numbers, and '_'")
    @NotBlank(message = "Community name is required")
    @Size(min = 3, message = "Community name must have at least 3 characters")
    @Size(max = 50, message = "Community name is too long")
    private String name;
    @NotBlank(message = "Community display name is required")
    @Size(min = 3, message = "Display name must have at least 3 characters")
    @Size(max = 100, message = "Display name is too long")
    private String displayName;
    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description is too long")
    private String description;
    private Integer memberCount;
    private Integer postCount;
    private String iconUrl;
    private Instant createdAt;
}
