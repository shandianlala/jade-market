package com.jade.controller;

import com.jade.dto.CreatePostRequest;
import com.jade.dto.PostDTO;
import com.jade.dto.ResultDO;
import com.jade.dto.UpdatePostStatusRequest;
import com.jade.entity.Post;
import com.jade.service.CommentService;
import com.jade.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/posts")
@Tag(name = "帖子管理接口", description = "帖子的创建、查询和管理相关接口")
public class PostController {
    
    @Autowired
    private PostService postService;
    @Autowired
    private CommentService commentService;

    @PostMapping
    @Operation(summary = "创建帖子", description = "创建一个新的购物分享帖子")
    public ResponseEntity<ResultDO<PostDTO>> createPost(@RequestBody CreatePostRequest request) {
        LocalDateTime localDateTime = LocalDateTime.ofEpochSecond(request.getPurchaseTime()/1000, 0, ZoneOffset.UTC);
        PostDTO post = postService.createPost(request.getUserId(), request.getMerchantId(), localDateTime, request.getType(),
                request.getContent(), request.getImages(), request.getTransactionScreenshots());
        return ResponseEntity.ok(ResultDO.success(post));
    }
    
    @GetMapping
    @Operation(summary = "获取帖子列表", description = "分页获取帖子列表，支持按用户和状态筛选")
    public ResponseEntity<ResultDO<Page<PostDTO>>> getPosts(
            @Parameter(description = "用户ID")
            @RequestParam(required = false) Long userId,
            @Parameter(description = "帖子状态")
            @RequestParam(required = false) Post.PostStatus status,
            @Parameter(description = "页码", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<PostDTO> posts;
        
        if (userId != null) {
            posts = postService.getUserPosts(userId, pageable);
        } else if (status != null) {
            posts = postService.getPostsByStatus(status, pageable);
        } else {
            posts = postService.getTopPosts(pageable);
        }
        
        return ResponseEntity.ok(ResultDO.success(posts));
    }

    @GetMapping("/merchant/{merchantId}")
    @Operation(summary = "获取商家帖子列表", description = "根据商家ID分页获取帖子列表，按创建时间倒序")
    public ResponseEntity<ResultDO<Page<PostDTO>>> getPostsByMerchantId(
            @Parameter(description = "商家ID", required = true)
            @PathVariable Long merchantId,
            @Parameter(description = "页码（从第一页开始）", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        // Spring Data JPA 的分页是从0开始的，page=1 实际上是第二页。
        page = page - 1;
        Pageable pageable = PageRequest.of(page, size);
        Page<PostDTO> posts = postService.getPostsByMerchantId(merchantId, pageable);
        return ResponseEntity.ok(ResultDO.success(posts));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取帖子详情", description = "根据ID获取指定帖子的详细信息")
    public ResponseEntity<ResultDO<PostDTO>> getPost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long id) {
        Optional<PostDTO> post = postService.getPostById(id);
        post.ifPresent(postDTO -> {
            long countByPostId = commentService.countByPostId(postDTO.getId());
            postDTO.setCommentCount((int) countByPostId);
        });
        return post.map(postDTO -> ResponseEntity.ok(ResultDO.success(postDTO)))
                .orElse(ResponseEntity.badRequest().body(ResultDO.failure("帖子不存在")));
    }
    
    @PostMapping("/{id}/status")
    @Operation(summary = "更新帖子状态", description = "更新指定帖子的状态")
    public ResponseEntity<ResultDO<PostDTO>> updatePostStatus(
            @PathVariable Long id,
            @RequestBody UpdatePostStatusRequest request) {
        PostDTO post = postService.updatePostStatus(id, request.getStatus());
        return ResponseEntity.ok(ResultDO.success(post));
    }
    
    @PostMapping("/{id}")
    @Operation(summary = "删除帖子", description = "删除指定帖子")
    public ResponseEntity<ResultDO<Void>> deletePost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.ok(ResultDO.success(null));
    }
}