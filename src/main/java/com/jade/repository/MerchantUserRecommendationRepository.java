package com.jade.repository;

import com.jade.entity.MerchantUserRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface MerchantUserRecommendationRepository extends JpaRepository<MerchantUserRecommendation, Long> {
    
    Optional<MerchantUserRecommendation> findByUserIdAndMerchantId(Long userId, Long merchantId);
    
    boolean existsByUserIdAndMerchantId(Long userId, Long merchantId);
    
    long countByMerchantIdAndStatus(Long merchantId, MerchantUserRecommendation.RecommendationStatus status);
    
    @Transactional
    void deleteByMerchantId(Long merchantId);
}