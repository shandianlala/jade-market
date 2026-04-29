package com.jade.service;

import com.jade.entity.Merchant;
import com.jade.repository.MerchantRepository;
import com.jade.repository.MerchantUserRecommendationRepository;
import com.jade.repository.PostRepository;
import com.jade.util.OSSUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MerchantService {
    
    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private MerchantUserRecommendationRepository merchantUserRecommendationRepository;
    
    public Merchant createMerchant(String name, Merchant.Platform platform, String customPlatform) {
        if (merchantRepository.findByName(name).isPresent()) {
            throw new RuntimeException("商家名称已存在");
        }
        
        Merchant merchant = new Merchant();
        merchant.setName(name);
        
        if (customPlatform != null && !customPlatform.trim().isEmpty()) {
            merchant.setCustomPlatform(customPlatform);
        } else {
            merchant.setPlatform(platform);
        }
        
        return merchantRepository.save(merchant);
    }
    
    public List<Merchant> getAllMerchants() {
        return merchantRepository.findAll(Sort.by(Sort.Direction.DESC, "createTime"));
    }
    
    public Optional<Merchant> getMerchantById(Long id) {
        return merchantRepository.findById(id);
    }
    
    public Merchant updateMerchant(Long id, String name, Merchant.Platform platform, String imageUrl, String description, Integer recommendedCount, Integer notRecommendedCount) {
        Merchant merchant = merchantRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Merchant not found"));
        
        if (name != null) merchant.setName(name);
        if (platform != null) merchant.setPlatform(platform);
        if (imageUrl != null) {
            merchant.setImageOssMetadata(OSSUtil.convertToOSSMetadata(imageUrl));
        }
        if (description != null) merchant.setDescription(description);
        if (recommendedCount != null) merchant.setRecommendedCount(recommendedCount);
        if (notRecommendedCount != null) merchant.setNotRecommendedCount(notRecommendedCount);
        
        return merchantRepository.save(merchant);
    }
    
    /**
     * 删除商家及其关联数据（物理删除）
     */
    @Transactional
    public void deleteMerchant(Long id) {
        // 先删除商家相关的帖子数据
        postRepository.deleteByMerchantId(id);
        
        // 删除商家相关的用户推荐数据
        merchantUserRecommendationRepository.deleteByMerchantId(id);
        
        // 最后删除商家本身
        merchantRepository.deleteById(id);
    }
}