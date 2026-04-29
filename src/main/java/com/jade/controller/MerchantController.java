package com.jade.controller;

import com.jade.dto.CreateMerchantRequest;
import com.jade.dto.MerchantDTO;
import com.jade.dto.ResultDO;
import com.jade.dto.UpdateMerchantRequest;
import com.jade.entity.Merchant;
import com.jade.entity.MerchantUserRecommendation;
import com.jade.entity.User;
import com.jade.repository.MerchantUserRecommendationRepository;
import com.jade.repository.UserRepository;
import com.jade.service.MerchantService;
import com.jade.util.DTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/merchants")
@Tag(name = "商家管理接口", description = "商家信息的增删改查相关接口")
public class MerchantController {
    
    @Autowired
    private MerchantService merchantService;
    
    @Autowired
    private DTOMapper dtoMapper;
    
    @Autowired
    private MerchantUserRecommendationRepository recommendationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @PostMapping
    @Operation(summary = "创建商家", description = "创建一个新的商家信息")
    public ResponseEntity<ResultDO<MerchantDTO>> createMerchant(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "商家创建请求")
            @RequestBody CreateMerchantRequest request) {
        try {
            Merchant merchant = merchantService.createMerchant(request.getName(), request.getPlatform(), request.getCustomPlatform());
            MerchantDTO merchantDTO = dtoMapper.toMerchantDTO(merchant);
            return ResponseEntity.ok(ResultDO.success(merchantDTO));
        } catch (RuntimeException e) {
            if ("商家名称已存在".equals(e.getMessage())) {
                return ResponseEntity.badRequest().body(ResultDO.failure("商家名称已存在"));
            }
            throw e;
        }
    }
    
    @GetMapping
    @Operation(summary = "获取所有商家", description = "获取系统中所有的商家列表")
    public ResponseEntity<ResultDO<List<MerchantDTO>>> getAllMerchants() {
        List<Merchant> merchants = merchantService.getAllMerchants();
        List<MerchantDTO> merchantDTOs = merchants.stream()
            .map(merchantObj -> {
                MerchantDTO merchantDTO = dtoMapper.toMerchantDTO(merchantObj);
                // 动态计算推荐和不推荐数量
                calculateRecommendationCounts(merchantObj.getId(), merchantDTO);
                return merchantDTO;
            })
            .collect(Collectors.toList());
        return ResponseEntity.ok(ResultDO.success(merchantDTOs));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取商家详情", description = "根据ID获取指定商家的详细信息")
    public ResponseEntity<ResultDO<MerchantDTO>> getMerchant(
            @Parameter(description = "商家ID", required = true)
            @PathVariable Long id) {
        Optional<Merchant> merchant = merchantService.getMerchantById(id);
        return merchant.map(merchantObj -> {
            MerchantDTO merchantDTO = dtoMapper.toMerchantDTO(merchantObj);
            // 动态计算推荐和不推荐数量
            calculateRecommendationCounts(id, merchantDTO);
            return ResponseEntity.ok(ResultDO.success(merchantDTO));
        }).orElse(ResponseEntity.badRequest().body(ResultDO.failure("商家不存在")));
    }
    
    /**
     * 计算商家的推荐和不推荐数量
     * 包括：默认值 + 用户推荐数量 + 帖子推荐数量
     */
    private void calculateRecommendationCounts(Long merchantId, MerchantDTO merchantDTO) {
        // 获取用户推荐数量
        long userRecommendedCount = recommendationRepository.countByMerchantIdAndStatus(
            merchantId, MerchantUserRecommendation.RecommendationStatus.RECOMMENDED);
        long userNotRecommendedCount = recommendationRepository.countByMerchantIdAndStatus(
            merchantId, MerchantUserRecommendation.RecommendationStatus.NOT_RECOMMENDED);
        
        // 计算总数 = 默认值 + 用户推荐 + 帖子推荐
        int totalRecommended = merchantDTO.getRecommendedCount() != null ? merchantDTO.getRecommendedCount() : 0;
        int totalNotRecommended = merchantDTO.getNotRecommendedCount() != null ? merchantDTO.getNotRecommendedCount() : 0;
        
        totalRecommended += (int) (userRecommendedCount);
        totalNotRecommended += (int) (userNotRecommendedCount);
        
        merchantDTO.setRecommendedCount(totalRecommended);
        merchantDTO.setNotRecommendedCount(totalNotRecommended);
    }
    
    @PostMapping("/{id}")
    @Operation(summary = "更新商家信息", description = "更新指定商家的信息")
    public ResponseEntity<ResultDO<MerchantDTO>> updateMerchant(
            @Parameter(description = "商家ID", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "商家更新请求")
            @RequestBody UpdateMerchantRequest request) {
        Merchant merchant = merchantService.updateMerchant(id, request.getName(), request.getPlatform(), request.getImageUrl(), request.getDescription(), request.getRecommendedCount(), request.getNotRecommendedCount());
        MerchantDTO merchantDTO = dtoMapper.toMerchantDTO(merchant);
        return ResponseEntity.ok(ResultDO.success(merchantDTO));
    }
    
    @PostMapping("/delete/{id}")
    @Operation(summary = "删除商家", description = "删除指定商家")
    public ResponseEntity<ResultDO<Void>> deleteMerchant(
            @Parameter(description = "商家ID", required = true)
            @PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty() || !user.get().getIsAdmin()) {
            throw new RuntimeException("User not auth");
        }
        merchantService.deleteMerchant(id);
        return ResponseEntity.ok(ResultDO.success(null));
    }
}