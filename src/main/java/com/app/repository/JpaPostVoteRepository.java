package com.app.repository;

import com.app.model.PostVote;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/*Spring Data JPA implementation of PostVoteRepository, backed by the post_votes
  table. @Primary tells Spring to use this bean wherever PostVoteRepository is injected.*/

@Primary
public interface JpaPostVoteRepository extends JpaRepository<PostVote, UUID>, PostVoteRepository {
}
