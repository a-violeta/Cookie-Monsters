package com.app.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/*JPA entity for an uploaded post image: storage path, original file name, and
  which filter (if any) was applied to it.*/

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "media")
public class Media {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String path;
    private String fileName;
    private LocalDateTime createdAt;
    @Enumerated(EnumType.STRING)
    private MediaType type;

    private Integer filter;

    public Media() {
        this.path = "";
        this.fileName = "";
        this.createdAt = LocalDateTime.now();
        this.type = MediaType.IMAGE;
        this.filter = null;
    }

    public Media(String path, String fileName, MediaType type, Integer filter) {
        this.path = path;
        this.fileName = fileName;
        this.createdAt = LocalDateTime.now();
        this.type = type;
        this.filter = filter;
    }
}