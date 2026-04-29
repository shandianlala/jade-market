package com.jade.controller;

import com.jade.dto.*;
import com.jade.entity.User;
import com.jade.repository.UserRepository;
import com.jade.service.PersonalCenterService;
import com.jade.service.UserAccessTimeService;
import com.jade.service.UserFeedbackService;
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

import java.util.Optional;

@RestController
@RequestMapping("/api/personal")
@Tag(name = "个人中心接口", description = "用户个人中心相关的数据查询接口")
public class PersonalCenterController {
    
    @Autowired
    private PersonalCenterService personalCenterService;
    
    @Autowired
    private UserAccessTimeService userAccessTimeService;
    
    @Autowired
    private UserFeedbackService userFeedbackService;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/{userId}/posts")
    @Operation(summary = "获取我的帖子", description = "分页获取用户自己发布的帖子")
    public ResponseEntity<ResultDO<Page<PostDTO>>> getMyPosts(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId,
            @Parameter(description = "页码", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<PostDTO> posts = personalCenterService.getUserPosts(userId, pageable);
        return ResponseEntity.ok(ResultDO.success(posts));
    }
    
    @GetMapping("/{userId}/comments")
    @Operation(summary = "获取我的评论", description = "分页获取用户自己发表的评论")
    public ResponseEntity<ResultDO<Page<CommentDTO>>> getMyComments(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId,
            @Parameter(description = "页码", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<CommentDTO> comments = personalCenterService.getUserComments(userId, pageable);
        return ResponseEntity.ok(ResultDO.success(comments));
    }

    @GetMapping("/{userId}/comments-received")
    @Operation(summary = "获取收到的评论", description = "分页获取用户帖子收到的评论")
    public ResponseEntity<ResultDO<Page<CommentDTO>>> getCommentsReceived(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId,
            @Parameter(description = "页码", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<CommentDTO> comments = personalCenterService.getCommentsReceived(userId, pageable);
        
        userAccessTimeService.updateCommentReceivedViewTime(userId);
        
        return ResponseEntity.ok(ResultDO.success(comments));
    }
    
    @GetMapping("/{userId}/likes")
    @Operation(summary = "获取我的点赞", description = "分页获取用户点赞过的内容")
    public ResponseEntity<ResultDO<Page<LikeDTO>>> getMyLikes(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId,
            @Parameter(description = "页码", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<LikeDTO> likes = personalCenterService.getUserLikes(userId, pageable);
        return ResponseEntity.ok(ResultDO.success(likes));
    }
    
    @GetMapping("/{userId}/likes-received")
    @Operation(summary = "获取收到的点赞", description = "分页获取用户帖子收到的点赞")
    public ResponseEntity<ResultDO<Page<LikeDTO>>> getLikesReceived(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId,
            @Parameter(description = "页码", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<LikeDTO> likes = personalCenterService.getLikesReceived(userId, pageable);
        
        userAccessTimeService.updateLikeReceivedViewTime(userId);
        
        return ResponseEntity.ok(ResultDO.success(likes));
    }
    
    @GetMapping("/{userId}/unread-counts")
    @Operation(summary = "获取未读数量", description = "获取用户收到的评论和点赞的未读数量")
    public ResponseEntity<ResultDO<UnreadCountDTO>> getUnreadCounts(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId) {
        
        UnreadCountDTO unreadCounts = personalCenterService.getUnreadCounts(userId);
        return ResponseEntity.ok(ResultDO.success(unreadCounts));
    }
    
    @PostMapping("/{userId}/feedback")
    @Operation(summary = "提交用户反馈", description = "用户提交反馈信息")
    public ResponseEntity<ResultDO<FeedbackDTO>> submitFeedback(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId,
            @RequestBody CreateFeedbackRequest request) {
        
        request.setUserId(userId);
        FeedbackDTO feedback = userFeedbackService.createFeedback(request);
        return ResponseEntity.ok(ResultDO.success(feedback));
    }
    
    @GetMapping("/get/feedback")
    @Operation(summary = "获取用户反馈列表", description = "分页获取用户的反馈信息，按创建时间倒序")
    public ResponseEntity<ResultDO<Page<FeedbackDTO>>> getUserFeedbacks(
            @Parameter(description = "页码", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty() || !user.get().getIsAdmin()) {
            throw new RuntimeException("User not auth");
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<FeedbackDTO> feedbacks = userFeedbackService.getAllFeedbacks(pageable);
        return ResponseEntity.ok(ResultDO.success(feedbacks));
    }

}