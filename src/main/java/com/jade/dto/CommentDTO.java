package com.jade.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentDTO {
    private Long id;
    private PostDTO post;
    private UserDTO user;
    private CommentDTO parent;
    private Long parentId;
    private Long targetUserId;
    private List<CommentDTO> replies;
    private String content;
    private List<String> imagesPresignedUrls;
    private String ipRegion;
    private Integer likeCount;
    private Boolean isLike;
    private Integer dislikeCount;
    private LocalDateTime createTime;

    public CommentDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public PostDTO getPost() { return post; }
    public void setPost(PostDTO post) { this.post = post; }
    
    public UserDTO getUser() { return user; }
    public void setUser(UserDTO user) { this.user = user; }
    
    public CommentDTO getParent() { return parent; }
    public void setParent(CommentDTO parent) { this.parent = parent; }
    
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    
    public Long getTargetUserId() { return targetUserId; }
    public void setTargetUserId(Long targetUserId) { this.targetUserId = targetUserId; }
    
    public List<CommentDTO> getReplies() { return replies; }
    public void setReplies(List<CommentDTO> replies) { this.replies = replies; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public List<String> getImagesPresignedUrls() { return imagesPresignedUrls; }
    public void setImagesPresignedUrls(List<String> imagesPresignedUrls) { this.imagesPresignedUrls = imagesPresignedUrls; }
    
    public String getIpRegion() { return ipRegion; }
    public void setIpRegion(String ipRegion) { this.ipRegion = ipRegion; }
    
    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }
    
    public Integer getDislikeCount() { return dislikeCount; }
    public void setDislikeCount(Integer dislikeCount) { this.dislikeCount = dislikeCount; }
    
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}