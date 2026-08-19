package com.app.controller;

import com.app.dto.PostDto;
import com.app.dto.PostUpdateRequest;
import com.app.mapper.PostMapper;
import com.app.model.Post;
import com.app.response.ApiResponse;
import com.app.service.AsyncLoggerService;
import com.app.service.PostAbstract;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

// REST endpoints under /posts: list all or by subreddit, fetch/create/edit/delete a post, and vote on it.

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostAbstract postService;
    private final PostMapper postMapper;
    private final AsyncLoggerService asyncLogger;

    @GetMapping
    public ApiResponse<List<PostDto>> listAllPosts(@RequestParam(required = false) String subreddit, Authentication authentication) {

        String username = null;
        if (authentication != null) {
            username = authentication.getName();
        }

        if (subreddit == null) {
            return ApiResponse.ok(postService.listPosts(username).stream().map(postMapper::toDto).toList());
        }

        return ApiResponse.ok(postService.listPostsBySubreddit(subreddit, username).stream().map(postMapper::toDto).toList());
    }

    @GetMapping("/{id}")
    public ApiResponse<PostDto> getPost(@PathVariable UUID id,  Authentication authentication) {

        String username = null;
        if (authentication != null) {
            username = authentication.getName();
        }

        return ApiResponse.ok(postMapper.toDto(postService.findPostById(id, username)));
    }

    @PostMapping(consumes = {"multipart/form-data"})
    public ApiResponse<PostDto> createPost(@Valid @ModelAttribute PostDto dto, Authentication authentication) {
        Post created = postService.addPost(
                dto.getTitle(),
                dto.getContent(),
                dto.getSubreddit(),
                authentication.getName(),
                dto.getImage(),
                dto.getFilter()
        );
        asyncLogger.logInfo("Post created: " + created.getId() + " by " + authentication.getName());
        return ApiResponse.ok(postMapper.toDto(created));
    }

    @PutMapping("/{id}")
    public ApiResponse<PostDto> editPost(@PathVariable UUID id, @Valid @RequestBody PostUpdateRequest dto, Authentication authentication) {
        // authorship check is in PostUseCases
        Post updated = postService.editPost(id, dto.getTitle(), dto.getContent(), authentication.getName());
        asyncLogger.logInfo("Post edited: " + id + " by " + authentication.getName());
        return ApiResponse.ok(postMapper.toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePost(@PathVariable UUID id, Authentication authentication) {
        postService.deletePost(id, authentication.getName());
        asyncLogger.logInfo("Post deleted: " + id + " by " + authentication.getName());
        return ApiResponse.message("The post was deleted successfully");
    }

    @PutMapping("/{id}/vote")
    public ApiResponse<PostDto> votePost(@PathVariable UUID id, @RequestBody Map<String, String> requestBody, Authentication authentication) {
        String voteType = requestBody.get("voteType");
        Post updated = postService.votePost(id, voteType, authentication.getName());
        asyncLogger.logInfo("Post " + id + " voted " + voteType + " by " + authentication.getName());
        return ApiResponse.ok(postMapper.toDto(updated));
    }
}
