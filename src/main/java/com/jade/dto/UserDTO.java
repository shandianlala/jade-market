package com.jade.dto;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
public class UserDTO {
    private Long id;
//    private String openId;
    private String nickname;
    private String avatarPresignedUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Boolean isAdmin;

    public UserDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
//    public String getOpenId() { return openId; }
//    public void setOpenId(String openId) { this.openId = openId; }
    
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    
    public String getAvatarPresignedUrl() { return avatarPresignedUrl; }
    public void setAvatarPresignedUrl(String avatarPresignedUrl) { this.avatarPresignedUrl = avatarPresignedUrl; }
    
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    
    public Boolean getIsAdmin() { return isAdmin; }
    public void setIsAdmin(Boolean isAdmin) { this.isAdmin = isAdmin; }
}