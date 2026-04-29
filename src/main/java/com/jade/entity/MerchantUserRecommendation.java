package com.jade.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "merchant_user_recommendations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "merchant_id"})
})
public class MerchantUserRecommendation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecommendationStatus status = RecommendationStatus.UNKNOWN;
    
    @Column(nullable = false, columnDefinition = "datetime(6) default CURRENT_TIMESTAMP(6)")
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    public enum RecommendationStatus {
        RECOMMENDED,    // 推荐
        NOT_RECOMMENDED, // 不推荐
        UNKNOWN         // 未知（初始状态）
    }
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}