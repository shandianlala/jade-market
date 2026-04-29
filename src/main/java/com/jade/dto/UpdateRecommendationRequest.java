package com.jade.dto;

import com.jade.entity.MerchantUserRecommendation;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "更新商家推荐状态请求")
public class UpdateRecommendationRequest {

    @Schema(description = "推荐状态", required = true, example = "RECOMMENDED", allowableValues = {"RECOMMENDED", "NOT_RECOMMENDED"})
    private MerchantUserRecommendation.RecommendationStatus status;


    public UpdateRecommendationRequest() {
    }

    public UpdateRecommendationRequest(MerchantUserRecommendation.RecommendationStatus status) {
        this.status = status;
    }

    public MerchantUserRecommendation.RecommendationStatus getStatus() {
        return status;
    }

    public void setStatus(MerchantUserRecommendation.RecommendationStatus status) {
        this.status = status;
    }
}