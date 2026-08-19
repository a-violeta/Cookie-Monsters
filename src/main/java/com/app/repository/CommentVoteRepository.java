package com.app.repository;

import com.app.model.Comment;
import com.app.model.CommentVote;
import com.app.model.User;

import java.util.Optional;

// Persistence contract for CommentVote, implemented by JpaCommentVoteRepository.

public interface CommentVoteRepository {
    CommentVote save(CommentVote vote);
    Optional<CommentVote> findByCommentAndAuthor(Comment comment, User currentUser);

    void deleteAllByComment(Comment comment);
}
