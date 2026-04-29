package com.jade.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public class CreateCommentRequest {
    
    @Schema(description = "帖子ID", required = true)
    private Long postId;
    
    @Schema(description = "用户ID", required = true)
    private Long userId;
    
    @Schema(description = "父评论ID")
    private Long parentId;
    
    @Schema(description = "评论内容", required = true)
    private String content;
    
    @Schema(description = "图片URL列表")
    private List<String> images;
    
    @Schema(description = "IP地区信息", required = true)
    private String ipRegion;

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public String getIpRegion() {
        return ipRegion;
    }

    public void setIpRegion(String ipRegion) {
        this.ipRegion = ipRegion;
    }
}