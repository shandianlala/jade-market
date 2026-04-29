package com.jade.dto;

import com.jade.entity.Merchant;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "商家创建请求")
public class CreateMerchantRequest {
    @Schema(description = "商家名称", required = true, example = "天猫旗舰店")
    private String name;
    
    @Schema(description = "平台类型", example = "TAOBAO")
    private Merchant.Platform platform;

    @Schema(description = "自定义平台", example = "自定义平台名称")
    private String customPlatform;

    public CreateMerchantRequest() {
    }

    public CreateMerchantRequest(String name, Merchant.Platform platform, String customPlatform) {
        this.name = name;
        this.platform = platform;
        this.customPlatform = customPlatform;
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

    public String getCustomPlatform() {
        return customPlatform;
    }

    public void setCustomPlatform(String customPlatform) {
        this.customPlatform = customPlatform;
    }
}