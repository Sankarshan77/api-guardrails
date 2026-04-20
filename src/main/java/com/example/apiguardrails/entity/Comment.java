package com.example.apiguardrails.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
@Data
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private Post post;
    
    @Column(name = "author_id")
    private Long authorId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "author_type")
    private AuthorType authorType;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "depth_level")
    private Integer depthLevel;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
}
