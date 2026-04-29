package com.jade.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class CreateFeedbackRequest {
    @Schema(description = "用户ID", required = true)
    private Long userId;

    @Schema(description = "反馈内容", required = true)
    private String content;

    @Schema(description = "图片URL列表")
    private List<String> images;
}