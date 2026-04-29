package com.jade.dto;

import lombok.Data;

@Data
public class UnreadCountDTO {
    private Long userId;
    private Integer unreadCommentsCount;
    private Integer unreadLikesCount;
    
    public UnreadCountDTO(Long userId, Integer unreadCommentsCount, Integer unreadLikesCount) {
        this.userId = userId;
        this.unreadCommentsCount = unreadCommentsCount;
        this.unreadLikesCount = unreadLikesCount;
    }
}