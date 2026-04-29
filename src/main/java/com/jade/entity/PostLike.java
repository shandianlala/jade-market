//package com.jade.entity;
//
//import jakarta.persistence.*;
//import lombok.Data;
//
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "post_likes", uniqueConstraints = {
//    @UniqueConstraint(columnNames = {"user_id", "post_id"})
//})
//@Data
//public class PostLike {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;
//
//    @ManyToOne
//    @JoinColumn(name = "post_id", nullable = false)
//    private Post post;
//
//    @Column(nullable = false)
//    private LocalDateTime createTime;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private LikeStatus status = LikeStatus.UNKNOWN;
//
//    @PrePersist
//    protected void onCreate() {
//        createTime = LocalDateTime.now();
//    }
//
//    public enum LikeStatus {
//        LIKE,      // 点赞
//        DISLIKE,     // 取消点赞
//        UNKNOWN      // 未知（初始状态）
//    }
//
//    public Long getId() { return id; }
//    public void setId(Long id) { this.id = id; }
//    public User getUser() { return user; }
//    public void setUser(User user) { this.user = user; }
//    public Post getPost() { return post; }
//    public void setPost(Post post) { this.post = post; }
//    public LocalDateTime getCreateTime() { return createTime; }
//    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
//
//    public LikeStatus getStatus() { return status; }
//    public void setStatus(LikeStatus status) { this.status = status; }
//}