//package com.jade.entity;
//
//import jakarta.persistence.*;
//import lombok.Data;
//
//import java.time.LocalDateTime;
//
//@Data
//@Entity
//@Table(name = "comment_likes", uniqueConstraints = {
//    @UniqueConstraint(columnNames = {"comment_id", "user_id"})
//})
//public class CommentLike {
//
//    public enum LikeStatus {
//        LIKED,
//        CANCELLED
//    }
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne
//    @JoinColumn(name = "comment_id", nullable = false)
//    private Comment comment;
//
//    @ManyToOne
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private LikeStatus status = LikeStatus.LIKED;
//
//    @Column(nullable = false)
//    private LocalDateTime createTime;
//
//    private LocalDateTime updateTime;
//
//    @PrePersist
//    protected void onCreate() {
//        createTime = LocalDateTime.now();
//        updateTime = LocalDateTime.now();
//    }
//
//    @PreUpdate
//    protected void onUpdate() {
//        updateTime = LocalDateTime.now();
//    }
//
//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }
//
//    public Comment getComment() { return comment; }
//    public void setComment(Comment comment) { this.comment = comment; }
//
//    public User getUser() { return user; }
//    public void setUser(User user) { this.user = user; }
//
//    public LikeStatus getStatus() { return status; }
//    public void setStatus(LikeStatus status) { this.status = status; }
//
//    public LocalDateTime getCreateTime() { return createTime; }
//    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
//
//    public LocalDateTime getUpdateTime() { return updateTime; }
//    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
//}