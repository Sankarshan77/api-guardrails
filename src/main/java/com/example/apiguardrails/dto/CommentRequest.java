package com.example.apiguardrails.dto;

import lombok.Data;

@Data
public class CommentRequest {
    private Long authorId;
    private String authorType; // USER or BOT
    private String content;
    private Long parentCommentId; // Optional for threaded comments
}
