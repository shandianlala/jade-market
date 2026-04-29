package com.jade.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "likes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "target_id", "type"})
})
public class Like {
    
    public enum LikeType {
        POST,       // 帖子点赞
        COMMENT     // 评论点赞
    }
    
    public enum LikeStatus {
        LIKE,       // 点赞
        DISLIKE,    // 取消点赞
        UNKNOWN     // 未知（初始状态）
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "target_id", nullable = false)
    private Long targetId;
    
    @Column(name = "target_user_id", nullable = false)
    private Long targetUserId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LikeType type;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LikeStatus status = LikeStatus.UNKNOWN;
    
    @Column(nullable = false)
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }
    
    public Long getTargetUserId() { return targetUserId; }
    public void setTargetUserId(Long targetUserId) { this.targetUserId = targetUserId; }
    
    public LikeType getType() { return type; }
    public void setType(LikeType type) { this.type = type; }
    
    public LikeStatus getStatus() { return status; }
    public void setStatus(LikeStatus status) { this.status = status; }
    
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}