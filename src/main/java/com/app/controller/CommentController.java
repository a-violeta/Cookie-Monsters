package com.app.controller;

import com.app.dto.CommentDto;
import com.app.mapper.CommentMapper;
import com.app.model.Comment;
import com.app.response.ApiResponse;
import com.app.service.AsyncLoggerService;
import com.app.service.CommentAbstract;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/*REST endpoints for comments: create under a post, fetch/edit/delete by id, list
  a post's comments, and vote - each delegates to CommentAbstract and maps the
  result through CommentMapper.*/

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentAbstract commentService;
    private final CommentMapper commentMapper;
    private final AsyncLoggerService asyncLogger;

    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<ApiResponse<CommentDto>> addComment(@PathVariable UUID postId, @Valid @RequestBody CommentDto dto,  Authentication authentication) {
        // CommentUseCases re-derives Post/User from the ids
        // CommentUseCases checks the person is a member of the post's community
        Comment created = commentService.addComment(dto.getContent(), postId, dto.getParentId(), authentication.getName());
        asyncLogger.logInfo("Comment created: " + created.getId() + " on post " + postId + " by " + authentication.getName());
        return ResponseEntity.ok(ApiResponse.ok(commentMapper.toDto(created)));
    }

    @GetMapping("/comments/{id}")
    public ResponseEntity<ApiResponse<CommentDto>> getComment(@PathVariable UUID id, Authentication authentication) {
        String username = null;
        if  (authentication != null) {
            username = authentication.getName();
        }
        return ResponseEntity.ok(ApiResponse.ok(commentMapper.toDto(commentService.findCommentById(id, username))));
    }

    @PutMapping("/comments/{id}")
    public ResponseEntity<ApiResponse<CommentDto>> editComment(@PathVariable UUID id, @Valid @RequestBody CommentDto dto, Authentication authentication) {
        Comment updated = commentService.editComment(id, dto.getContent(),authentication.getName());
        asyncLogger.logInfo("Comment edited: " + id + " by " + authentication.getName());
        return ResponseEntity.ok(ApiResponse.ok(commentMapper.toDto(updated)));
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<ApiResponse<Void>> removeComment(@PathVariable UUID id, Authentication authentication) {
        commentService.removeComment(id, authentication.getName());
        asyncLogger.logInfo("Comment deleted: " + id + " by " + authentication.getName());
        return ResponseEntity.ok(ApiResponse.message("Comment deleted successfully"));
    }

    @GetMapping("/posts/{id}/comments")
    public ResponseEntity<ApiResponse<List<CommentDto>>> listCommentsByPost(@PathVariable UUID id, Authentication authentication) {
        String username = null;
        if  (authentication != null) {
            username = authentication.getName();
        }
        return ResponseEntity.ok(ApiResponse.ok(commentService.listCommentByPostId(id, username).stream().map(commentMapper::toDto).toList()));
    }

    @PutMapping("/comments/{id}/vote")
    public ResponseEntity<ApiResponse<CommentDto>> voteComment(@PathVariable UUID id, @RequestBody Map<String, String>requestBody, Authentication authentication) {
        String voteType = requestBody.get("voteType");
        Comment updated = commentService.voteComment(id, voteType, authentication.getName());
        asyncLogger.logInfo("Comment " + id + " voted " + voteType + " by " + authentication.getName());
        return ResponseEntity.ok(ApiResponse.ok(commentMapper.toDto(updated)));
    }
}
