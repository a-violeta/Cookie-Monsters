package com.app.repository;

import com.app.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data JPA implementation of CommentRepository, backed by the comments table.

public interface JpaCommentRepository extends JpaRepository<Comment, Long>, CommentRepository {
}