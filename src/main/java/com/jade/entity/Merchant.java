package com.jade.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "merchants")
public class Merchant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column
    private Platform platform;

    @Column
    private String customPlatform;
    
    @Column(columnDefinition = "TEXT")
    private String imageOssMetadata;

    @Column(nullable = false, columnDefinition = "datetime(6) default CURRENT_TIMESTAMP(6)")
    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, columnDefinition = "integer default 0")
    private Integer recommendedCount = 0;

    @Column(nullable = false, columnDefinition = "integer default 0")
    private Integer notRecommendedCount = 0;
    
    public enum Platform {
        DOUYIN, XIAOHONGSHU, TAOBAO
    }

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Platform getPlatform() { return platform; }
    public void setPlatform(Platform platform) { this.platform = platform; }
    public String getCustomPlatform() { return customPlatform; }
    public void setCustomPlatform(String customPlatform) { this.customPlatform = customPlatform; }
    public String getImageOssMetadata() { return imageOssMetadata; }
    public void setImageOssMetadata(String imageOssMetadata) { this.imageOssMetadata = imageOssMetadata; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getRecommendedCount() { return recommendedCount; }
    public void setRecommendedCount(Integer recommendedCount) { this.recommendedCount = recommendedCount; }
    public Integer getNotRecommendedCount() { return notRecommendedCount; }
    public void setNotRecommendedCount(Integer notRecommendedCount) { this.notRecommendedCount = notRecommendedCount; }
}