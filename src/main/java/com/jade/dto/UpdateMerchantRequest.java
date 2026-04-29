package com.jade.dto;

import com.jade.entity.Merchant;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "商家更新请求")
public class UpdateMerchantRequest {
    @Schema(description = "商家名称", example = "天猫旗舰店")
    private String name;
    
    @Schema(description = "平台类型", example = "TAOBAO")
    private Merchant.Platform platform;
    
    @Schema(description = "商家图片URL", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "商家描述", example = "这是一家优质的商家")
    private String description;

    @Schema(description = "推荐数量", example = "10")
    private Integer recommendedCount;

    @Schema(description = "不推荐数量", example = "2")
    private Integer notRecommendedCount;

    public UpdateMerchantRequest() {
    }

    public UpdateMerchantRequest(String name, Merchant.Platform platform, String imageUrl, String description, Integer recommendedCount, Integer notRecommendedCount) {
        this.name = name;
        this.platform = platform;
        this.imageUrl = imageUrl;
        this.description = description;
        this.recommendedCount = recommendedCount;
        this.notRecommendedCount = notRecommendedCount;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Merchant.Platform getPlatform() {
        return platform;
    }

    public void setPlatform(Merchant.Platform platform) {
        this.platform = platform;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getRecommendedCount() {
        return recommendedCount;
    }

    public void setRecommendedCount(Integer recommendedCount) {
        this.recommendedCount = recommendedCount;
    }

    public Integer getNotRecommendedCount() {
        return notRecommendedCount;
    }

    public void setNotRecommendedCount(Integer notRecommendedCount) {
        this.notRecommendedCount = notRecommendedCount;
    }
}