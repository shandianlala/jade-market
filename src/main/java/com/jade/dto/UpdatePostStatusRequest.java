package com.jade.dto;

import com.jade.entity.Post;
import io.swagger.v3.oas.annotations.media.Schema;

public class UpdatePostStatusRequest {
    
    @Schema(description = "新状态", required = true)
    private Post.PostStatus status;

    public Post.PostStatus getStatus() {
        return status;
    }

    public void setStatus(Post.PostStatus status) {
        this.status = status;
    }
}