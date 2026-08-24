package com.app.repository;

import com.app.model.Post;
import org.springframework.stereotype.Repository;
import com.app.model.Comment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/*Persistence contract for Comment, implemented by JpaCommentRepository. Kept as
  its own interface (rather than using JpaRepository directly everywhere) so the
  service layer only depends on the operations it actually needs.*/

@Repository
public interface CommentRepository {
    Optional<Comment> findById(UUID id);
    Comment save(Comment comment);
    void delete(Comment comment);
    List<Comment> findAll();
    List<Comment> findAllByPost(Post post);
    boolean existsById(UUID id);
    List<Comment> findAllByPostAndParentIsNull(Post post);
    void deleteById(UUID id);

    void flush();
}
