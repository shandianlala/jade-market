package com.jade.dto;

import com.jade.entity.Like;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class LikeRequest {
    
    @Schema(description = "用户ID", required = true)
    private Long userId;
    
    @Schema(description = "帖子ID", required = true)
    private Long postId;

    @Schema(description = "点赞状态", required = true, allowableValues = {"LIKE", "DISLIKE"})
    private Like.LikeStatus status;


}