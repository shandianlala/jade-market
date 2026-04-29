package com.jade.controller;

import com.jade.dto.LikeRequest;
import com.jade.dto.PostLikeDTO;
import com.jade.dto.ResultDO;
import com.jade.entity.Like;
import com.jade.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/likes")
@Tag(name = "点赞管理接口", description = "帖子的点赞和取消点赞相关接口")
public class PostLikeController {


    @Autowired
    private PostService postService;

    @PostMapping
    @Operation(summary = "点赞/取消点赞帖子", description = "用户对帖子进行点赞或取消点赞")
    public ResponseEntity<ResultDO<PostLikeDTO>> likePost(@RequestBody LikeRequest request) {
        PostLikeDTO postLike = postService.updateLikeStatus(
            request.getUserId(), request.getPostId(), request.getStatus());
        return ResponseEntity.ok(ResultDO.success(postLike));
    }


    @GetMapping("/check")
    @Operation(summary = "检查点赞状态", description = "检查用户是否已经点赞过指定帖子")
    public ResponseEntity<ResultDO<Like.LikeStatus>> hasUserLikedPost(
            @Parameter(description = "用户ID", required = true)
            @RequestParam Long userId,
            @Parameter(description = "帖子ID", required = true)
            @RequestParam Long postId) {

        Optional<Like> like = postService.getUserLikedPost(postId, userId);
        Like.LikeStatus likeStatus = like.map(Like::getStatus).orElse(Like.LikeStatus.UNKNOWN);
        return ResponseEntity.ok(ResultDO.success(likeStatus));
    }
}