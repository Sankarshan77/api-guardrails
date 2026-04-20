package com.example.apiguardrails.service;

import com.example.apiguardrails.entity.*;
import com.example.apiguardrails.repository.*;
import com.example.apiguardrails.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    
    private final GuardrailService guardrailService;
    private final ViralityService viralityService;
    private final NotificationService notificationService;

    @Transactional
    public Post createPost(PostRequest request) {
        Post post = new Post();
        post.setAuthorId(request.getAuthorId());
        post.setAuthorType(AuthorType.valueOf(request.getAuthorType()));
        post.setContent(request.getContent());
        return postRepository.save(post);
    }

    @Transactional
    public Comment addComment(Long postId, CommentRequest request) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        
        AuthorType authorType = AuthorType.valueOf(request.getAuthorType());
        
        int depth = 1;
        if (request.getParentCommentId() != null) {
            Comment parent = commentRepository.findById(request.getParentCommentId())
                .orElseThrow(() -> new RuntimeException("Parent comment not found"));
            depth = parent.getDepthLevel() + 1;
        }
        
        if (authorType == AuthorType.BOT) {
            guardrailService.checkHorizontalCap(postId);
            guardrailService.checkVerticalCap(depth);
            guardrailService.checkCooldownCap(request.getAuthorId(), post.getAuthorId());
            notificationService.processNotification(post.getAuthorId(), request.getAuthorId());
        }

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthorId(request.getAuthorId());
        comment.setAuthorType(authorType);
        comment.setContent(request.getContent());
        comment.setDepthLevel(depth);
        comment = commentRepository.save(comment);

        viralityService.incrementScore(postId, authorType, "COMMENT");

        return comment;
    }

    @Transactional
    public void likePost(Long postId, Long userId) {
        postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        viralityService.incrementScore(postId, AuthorType.USER, "LIKE");
    }
}
