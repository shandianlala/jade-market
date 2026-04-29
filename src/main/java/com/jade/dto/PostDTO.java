package com.jade.dto;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostDTO {
    private Long id;
    private UserDTO user;
    private MerchantDTO merchant;
    private LocalDateTime purchaseTime;
    private String type;
    private String platform;
    private String content;
    private List<String> imagesPresignedUrls;
    private List<String> transactionScreenshotPresignedUrl;
    private String status;
    private Integer likeCount;
    private Integer disLikeCount;
    private Integer commentCount;
    private LocalDateTime createTime;

    public PostDTO() {}


}