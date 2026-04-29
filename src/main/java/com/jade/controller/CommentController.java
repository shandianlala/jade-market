package com.jade.controller;

import com.jade.dto.CommentDTO;
import com.jade.dto.CreateCommentRequest;
import com.jade.dto.ResultDO;
import com.jade.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/api/comments")
@Tag(name = "评论管理接口", description = "评论的创建、查询和管理相关接口")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @PostMapping
    @Operation(summary = "创建评论", description = "创建一条新的评论，支持回复功能")
    public ResponseEntity<ResultDO<Boolean>> createComment(@RequestBody CreateCommentRequest request) {

        boolean flag = commentService.createComment(request.getPostId(), request.getUserId(), request.getParentId(),
                request.getContent(), request.getImages(), request.getIpRegion());
        return ResponseEntity.ok(ResultDO.success(flag));
    }
    
    @GetMapping("/post/{postId}")
    @Operation(summary = "获取帖子评论", description = "分页获取指定帖子的所有评论")
    public ResponseEntity<ResultDO<Page<CommentDTO>>> getPostComments(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Parameter(description = "页码", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<CommentDTO> comments = commentService.getPostComments(postId, pageable);
        return ResponseEntity.ok(ResultDO.success(comments));
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户评论", description = "分页获取指定用户的所有评论")
    public ResponseEntity<ResultDO<Page<CommentDTO>>> getUserComments(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId,
            @Parameter(description = "页码", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<CommentDTO> comments = commentService.getUserComments(userId, pageable);
        return ResponseEntity.ok(ResultDO.success(comments));
    }
    
    @GetMapping("/{commentId}/replies")
    @Operation(summary = "获取评论回复", description = "获取指定评论的所有回复")
    public ResponseEntity<ResultDO<List<CommentDTO>>> getCommentReplies(
            @Parameter(description = "评论ID", required = true)
            @PathVariable Long commentId) {
        List<CommentDTO> replies = commentService.getCommentReplies(commentId);
        return ResponseEntity.ok(ResultDO.success(replies));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取评论详情", description = "根据ID获取指定评论的详细信息")
    public ResponseEntity<ResultDO<CommentDTO>> getComment(
            @Parameter(description = "评论ID", required = true)
            @PathVariable Long id) {
        Optional<CommentDTO> comment = commentService.getCommentById(id);
        return comment.map(commentDTO -> ResponseEntity.ok(ResultDO.success(commentDTO)))
                .orElse(ResponseEntity.badRequest().body(ResultDO.failure("评论不存在")));
    }

    @GetMapping("/post/{postId}/all")
    @Operation(summary = "获取帖子所有评论", description = "获取指定帖子的所有评论（无分页），包含两级嵌套结构")
    public ResponseEntity<ResultDO<List<CommentDTO>>> getAllPostComments(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        List<CommentDTO> comments = commentService.getAllPostCommentsWithReplies(postId, userId);
        return ResponseEntity.ok(ResultDO.success(comments));
    }
    
    @PostMapping("/{id}/delete")
    @Operation(summary = "删除评论", description = "删除指定评论")
    public ResponseEntity<ResultDO<Void>> deleteComment(
            @Parameter(description = "评论ID", required = true)
            @PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.ok(ResultDO.success(null));
    }
    
    @PostMapping("/{commentId}/like/{userId}")
    @Operation(summary = "点赞评论", description = "用户点赞指定评论")
    public ResponseEntity<ResultDO<Boolean>> likeComment(
            @Parameter(description = "评论ID", required = true)
            @PathVariable Long commentId,
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId) {
        boolean result = commentService.likeComment(commentId, userId);
        return ResponseEntity.ok(ResultDO.success(result));
    }
    
    @PostMapping("/{commentId}/unlike/{userId}")
    @Operation(summary = "取消点赞", description = "用户取消点赞指定评论")
    public ResponseEntity<ResultDO<Boolean>> unlikeComment(
            @Parameter(description = "评论ID", required = true)
            @PathVariable Long commentId,
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId) {
        boolean result = commentService.unlikeComment(commentId, userId);
        return ResponseEntity.ok(ResultDO.success(result));
    }
    
    @GetMapping("/{commentId}/like/status/{userId}")
    @Operation(summary = "获取点赞状态", description = "获取用户对评论的点赞状态")
    public ResponseEntity<ResultDO<Boolean>> getLikeStatus(
            @Parameter(description = "评论ID", required = true)
            @PathVariable Long commentId,
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId) {
        boolean hasLiked = commentService.hasUserLikedComment(commentId, userId);
        return ResponseEntity.ok(ResultDO.success(hasLiked));
    }
    
    @GetMapping("/{commentId}/like/count")
    @Operation(summary = "获取点赞数量", description = "获取评论的点赞数量")
    public ResponseEntity<ResultDO<Integer>> getLikeCount(
            @Parameter(description = "评论ID", required = true)
            @PathVariable Long commentId) {
        int likeCount = commentService.getCommentLikeCount(commentId);
        return ResponseEntity.ok(ResultDO.success(likeCount));
    }
}