package com.jade.dto;

import lombok.Data;
import lombok.ToString;

@Data
public class MerchantDTO {
    private Long id;
    private String name;
    private String platform;
    private String customPlatform;
    private String imageUrl;
    private String description;
    private Integer recommendedCount;
    private Integer notRecommendedCount;
    private java.time.LocalDateTime createTime;
    private java.time.LocalDateTime updateTime;

    public MerchantDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    
    public String getCustomPlatform() { return customPlatform; }
    public void setCustomPlatform(String customPlatform) { this.customPlatform = customPlatform; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Integer getRecommendedCount() { return recommendedCount; }
    public void setRecommendedCount(Integer recommendedCount) { this.recommendedCount = recommendedCount; }
    
    public Integer getNotRecommendedCount() { return notRecommendedCount; }
    public void setNotRecommendedCount(Integer notRecommendedCount) { this.notRecommendedCount = notRecommendedCount; }
    
    public java.time.LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(java.time.LocalDateTime createTime) { this.createTime = createTime; }
    
    public java.time.LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(java.time.LocalDateTime updateTime) { this.updateTime = updateTime; }
}