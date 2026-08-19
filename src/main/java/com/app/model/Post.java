package com.app.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/*JPA entity for a post: its community, author, title/content, vote counts,
  optional attached Media, its comments, and the isDeleted flag used for soft delete.*/

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"subreddit", "author", "commentList", "media"})
@Entity
@Table(name = "posts")
public class Post {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "community_id")
    private Community subreddit;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User author;

    @Column(length = 300)
    private String title;
    @Column(length = 10000)
    private String content;
    private Instant createdAt;
    private Instant updatedAt;

    private long upvotes;
    private long downvotes;
    private long score;

    private long commentCount;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean isDeleted = false;

    @Transient
    private String userVote;

    @OneToOne(cascade = CascadeType.ALL)
    // cascade: whatever operation happens to a Post, propagate that same operation to the Media automatically
    // consequence: deleting a Post also deletes the Media
    @JoinColumn(name = "media_id")
    private Media media;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<PostVote> votes;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<Comment> commentList;

    public Post() {
        this.subreddit = null;
        this.author = null;
        this.title = "";
        this.content = "";
        this.commentList = null;
        this.createdAt = Instant.now();
        this.media = null;
    }

    public Post(Community subreddit, User author, String title, String content, List<Comment> commentList, Media media) {
        this.subreddit = subreddit;
        this.author = author;
        this.title = title;
        this.content = content;
        this.commentList = commentList;
        this.createdAt = Instant.now();
        this.media = media;
    }
}