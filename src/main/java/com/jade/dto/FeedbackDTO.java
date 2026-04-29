package com.jade.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class FeedbackDTO {
    private Long id;
    private Long userId;
    private UserDTO user;
    private String content;
    private List<String> images;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}