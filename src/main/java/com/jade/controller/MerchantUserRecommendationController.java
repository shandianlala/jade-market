package com.jade.controller;

import com.jade.dto.ResultDO;
import com.jade.dto.UpdateRecommendationRequest;
import com.jade.entity.MerchantUserRecommendation;
import com.jade.service.MerchantUserRecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recommendations")
@Tag(name = "商家推荐管理接口", description = "用户对商家的推荐状态管理相关接口")
public class MerchantUserRecommendationController {
    
    @Autowired
    private MerchantUserRecommendationService recommendationService;
    
    @GetMapping("/user/{userId}/merchant/{merchantId}")
    @Operation(summary = "获取用户对商家的推荐状态", description = "获取指定用户对指定商家的推荐状态")
    public ResponseEntity<ResultDO<MerchantUserRecommendation.RecommendationStatus>> getRecommendationStatus(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId,
            @Parameter(description = "商家ID", required = true)
            @PathVariable Long merchantId) {
        
        MerchantUserRecommendation.RecommendationStatus status = 
            recommendationService.getUserRecommendationStatus(userId, merchantId);
        
        return ResponseEntity.ok(ResultDO.success(status));
    }
    
    @PostMapping("/user/{userId}/merchant/{merchantId}")
    @Operation(summary = "更新用户对商家的推荐状态", description = "更新指定用户对指定商家的推荐状态")
    public ResponseEntity<ResultDO<MerchantUserRecommendation.RecommendationStatus>> updateRecommendationStatus(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId,
            @Parameter(description = "商家ID", required = true)
            @PathVariable Long merchantId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "推荐状态更新请求")
            @RequestBody UpdateRecommendationRequest request) {
        
        MerchantUserRecommendation.RecommendationStatus status = 
            recommendationService.updateRecommendationStatus(userId, merchantId, request.getStatus());
        
        return ResponseEntity.ok(ResultDO.success(status));
    }

}