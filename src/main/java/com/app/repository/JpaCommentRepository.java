package com.app.repository;

import com.app.model.Comment;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

// Spring Data JPA implementation of CommentRepository, backed by the comments table.

@Primary
// fixed the ID type from Long to UUID to match the exact Comment entity primary key
// (every other Jpa*Repository already does this - this one keeps getting reverted)
public interface JpaCommentRepository extends JpaRepository<Comment, UUID>, CommentRepository {
}