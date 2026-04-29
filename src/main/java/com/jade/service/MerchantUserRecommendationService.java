package com.jade.service;

import com.jade.entity.MerchantUserRecommendation;
import com.jade.entity.Merchant;
import com.jade.entity.User;
import com.jade.repository.MerchantUserRecommendationRepository;
import com.jade.repository.MerchantRepository;
import com.jade.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class MerchantUserRecommendationService {
    
    @Autowired
    private MerchantUserRecommendationRepository recommendationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MerchantRepository merchantRepository;
    
    /**
     * 获取用户的商家推荐状态
     */
    public MerchantUserRecommendation.RecommendationStatus getUserRecommendationStatus(Long userId, Long merchantId) {
        Optional<MerchantUserRecommendation> recommendation = 
            recommendationRepository.findByUserIdAndMerchantId(userId, merchantId);
        
        return recommendation.map(MerchantUserRecommendation::getStatus)
                           .orElse(MerchantUserRecommendation.RecommendationStatus.UNKNOWN);
    }
    
    /**
     * 更新用户的商家推荐状态
     */
    @Transactional
    public MerchantUserRecommendation.RecommendationStatus updateRecommendationStatus(
            Long userId, Long merchantId, MerchantUserRecommendation.RecommendationStatus status) {
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Merchant merchant = merchantRepository.findById(merchantId)
            .orElseThrow(() -> new RuntimeException("商家不存在"));
        
        Optional<MerchantUserRecommendation> existingRecommendation = 
            recommendationRepository.findByUserIdAndMerchantId(userId, merchantId);
        
        MerchantUserRecommendation recommendation;
        
        if (existingRecommendation.isPresent()) {
            recommendation = existingRecommendation.get();
            recommendation.setStatus(status);
        } else {
            recommendation = new MerchantUserRecommendation();
            recommendation.setUser(user);
            recommendation.setMerchant(merchant);
            recommendation.setStatus(status);
        }
        
        recommendationRepository.save(recommendation);
        
        // 更新商家的推荐计数
//        updateMerchantRecommendationCounts(merchantId);
        
        return status;
    }
    
//    /**
//     * 更新商家的推荐和不推荐计数
//     */
//    @Transactional
//    public void updateMerchantRecommendationCounts(Long merchantId) {
//        Merchant merchant = merchantRepository.findById(merchantId)
//            .orElseThrow(() -> new RuntimeException("商家不存在"));
//
//        long recommendedCount = recommendationRepository.countByMerchantIdAndStatus(
//            merchantId, MerchantUserRecommendation.RecommendationStatus.RECOMMENDED);
//
//        long notRecommendedCount = recommendationRepository.countByMerchantIdAndStatus(
//            merchantId, MerchantUserRecommendation.RecommendationStatus.NOT_RECOMMENDED);
//
//        merchant.setRecommendedCount((int) recommendedCount);
//        merchant.setNotRecommendedCount((int) notRecommendedCount);
//
//        merchantRepository.save(merchant);
//    }
}