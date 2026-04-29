package com.jade.dto;

import com.jade.entity.Like;
import lombok.Data;

@Data
public class PostLikeRequest {
    private Long userId;
    private Long postId;
    private Like.LikeStatus status;
}