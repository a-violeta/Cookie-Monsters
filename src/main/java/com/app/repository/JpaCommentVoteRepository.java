package com.app.repository;

import com.app.model.CommentVote;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/*Spring Data JPA implementation of CommentVoteRepository, backed by the
  comment_votes table. @Primary tells Spring to use this bean wherever
  CommentVoteRepository is injected.*/

@Primary
public interface JpaCommentVoteRepository extends JpaRepository<CommentVote, UUID>, CommentVoteRepository {
}
