package com.jade.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class UpdateProfileRequest {
    
    @Schema(description = "新昵称")
    private String nickname;
    
    @Schema(description = "新头像URL")
    private String avatarUrl;

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
}