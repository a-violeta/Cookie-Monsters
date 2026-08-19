package com.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/*Wire format for a Comment: references its post/parent by id (not by nested
  object) to avoid circular JSON and keep sensitive fields off the wire - see
  PostDto for the full reasoning.*/
@Data
public class CommentDto {

    private UUID id;

    private UUID postId;

    private UUID parentId;

    @NotBlank(message = "Content is required")
    @Size(max = 1000, message = "Content is too long")
    private String content;
    private String author;
    private long upvotes;
    private long downvotes;
    private long score;
    private String userVote;

    private Instant createdAt;

    private Instant updatedAt;

    private List<CommentDto> replies;
}