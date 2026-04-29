package com.jade.dto;

import com.jade.entity.Post;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreatePostRequest {
    
    @Schema(description = "用户ID", required = true)
    private Long userId;
    
    @Schema(description = "商家ID", required = true)
    private Long merchantId;
    
    @Schema(description = "购买时间", required = true)
    private Long purchaseTime;
    
    @Schema(description = "帖子类型", required = true)
    private Post.PostType type;

//    @Schema(description = "平台类型", required = true)
//    private String platform;
    
    @Schema(description = "帖子内容", required = true)
    private String content;
    
    @Schema(description = "图片URL列表")
    private List<String> images;
    
    @Schema(description = "交易截图URL列表")
    private List<String> transactionScreenshots;




}