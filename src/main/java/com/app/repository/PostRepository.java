package com.app.repository;

import com.app.model.Post;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Persistence contract for Post, implemented by JpaPostRepository.

public interface PostRepository {
    Optional<Post> findById(UUID id);
    List<Post> findBySubredditName(String subredditName);
    Post save(Post post);
    void delete(Post post);
    List<Post> findAllByIsDeletedFalse();
}