package com.jade.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "posts")
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;
    
    @Column(nullable = false)
    private LocalDateTime purchaseTime;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PostType type;
    
    @Column(nullable = false)
    private String platform;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(columnDefinition = "TEXT")
    private String imagesOssMetadata;
    
    @Column(columnDefinition = "TEXT")
    private String transactionScreenshotOssMetadata;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PostStatus status = PostStatus.PENDING;
    
    private Integer likeCount = 0;
    private Integer disLikeCount = 0;
    private Integer commentCount = 0;
    
    @Column(nullable = false)
    private LocalDateTime createTime;
    
    public enum PostType {
        RECOMMENDED,    // 推荐
        NOT_RECOMMENDED, // 不推荐
    }
    
    public enum PostStatus {
        PENDING, REVIEWING, APPROVED, REJECTED
    }
    
    public enum Platform {
        DOUYIN, XIAOHONGSHU, TAOBAO
    }
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }


}