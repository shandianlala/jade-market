package com.jade.dto;

import java.time.LocalDateTime;

public class PostLikeDTO {
    private Long id;
    private UserDTO user;
    private PostDTO post;
    private LocalDateTime createTime;

    public PostLikeDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public UserDTO getUser() { return user; }
    public void setUser(UserDTO user) { this.user = user; }
    
    public PostDTO getPost() { return post; }
    public void setPost(PostDTO post) { this.post = post; }
    
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}